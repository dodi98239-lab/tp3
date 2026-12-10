package com.example.web;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import com.example.dao.ContrainteException;
import com.example.dao.ProduitDao;
import com.example.model.Produit;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private static final String VUE_LISTE = "/WEB-INF/views/produits/list.jsp";
    private static final String VUE_FORM = "/WEB-INF/views/produits/form.jsp";

    private ProduitDao dao;

    @Override
    public void init() {
        // Le DAO créé par AppInitListener
        dao = (ProduitDao) getServletContext().getAttribute("produitDao");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("new".equals(action)) {
            // Formulaire vide
            req.setAttribute("produit", new Produit());
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);

        } else if ("edit".equals(action)) {
            // Formulaire pré-rempli, ou 404 si l'id est invalide ou inconnu
            Produit produit = trouver(req.getParameter("id"));
            if (produit == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("produit", produit);
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);

        } else {
            // Liste : recherche par nom + tri (q et tri peuvent être absents)
            String q = req.getParameter("q");
            String tri = req.getParameter("tri");
            req.setAttribute("produits", dao.rechercher(q, tri));
            req.setAttribute("q", q);
            req.setAttribute("tri", tri);
            req.getRequestDispatcher(VUE_LISTE).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        if ("delete".equals(req.getParameter("action"))) {
            supprimer(req, resp);
        } else {
            enregistrer(req, resp);
        }
    }

    private void supprimer(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        Produit produit = trouver(req.getParameter("id"));
        if (produit == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            dao.supprimer(produit.getId());
            req.getSession().setAttribute("flash", "Produit « " + produit.getNom() + " » supprimé.");
        } catch (ContrainteException e) {
            // Produit déjà vendu (clé étrangère) : message clair au lieu d'une page d'exception
            req.getSession().setAttribute("flashErreur",
                    "Impossible de supprimer « " + produit.getNom() + " » : ce produit a déjà été vendu.");
        }
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    private void enregistrer(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idParam = nettoyer(req.getParameter("id"));
        String nom = nettoyer(req.getParameter("nom"));
        String description = nettoyer(req.getParameter("description"));
        String prixParam = nettoyer(req.getParameter("prix"));
        String stockParam = nettoyer(req.getParameter("stock"));

        // En modification, l'id doit correspondre à un produit existant
        Long id = null;
        if (!idParam.isEmpty()) {
            id = parseId(idParam);
            if (id == null || dao.trouverParId(id).isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        // ----- Validation -----
        Map<String, String> erreurs = new LinkedHashMap<>();

        if (nom.isEmpty()) {
            erreurs.put("nom", "Le nom est obligatoire.");
        } else if (nom.length() < 2 || nom.length() > 50) {
            erreurs.put("nom", "Le nom doit contenir entre 2 et 50 caractères.");
        }

        BigDecimal prix = null;
        if (prixParam.isEmpty()) {
            erreurs.put("prix", "Le prix est obligatoire.");
        } else {
            try {
                prix = new BigDecimal(prixParam.replace(',', '.'));
                if (prix.signum() <= 0) {
                    erreurs.put("prix", "Le prix doit être strictement positif.");
                }
            } catch (NumberFormatException e) {
                erreurs.put("prix", "Le prix doit être un nombre décimal.");
            }
        }

        int stock = 0; // vide = 0
        if (!stockParam.isEmpty()) {
            try {
                stock = Integer.parseInt(stockParam);
                if (stock < 0) {
                    erreurs.put("stock", "Le stock doit être supérieur ou égal à 0.");
                }
            } catch (NumberFormatException e) {
                erreurs.put("stock", "Le stock doit être un nombre entier.");
            }
        }

        if (description.length() > 255) {
            erreurs.put("description", "La description ne doit pas dépasser 255 caractères.");
        }

        // ----- Erreurs : on ré-affiche le formulaire (forward) -----
        if (!erreurs.isEmpty()) {
            // On renvoie les valeurs telles qu'elles ont été saisies (ex. prix "abc").
            // Pour la JSP, ${produit.nom} fonctionne aussi bien sur une Map que sur un Produit.
            Map<String, String> saisie = new LinkedHashMap<>();
            saisie.put("id", idParam);
            saisie.put("nom", nom);
            saisie.put("description", description);
            saisie.put("prix", prixParam);
            saisie.put("stock", stockParam);

            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", saisie);
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            return;
        }

        // ----- OK : enregistrer, message flash, redirect (pattern PRG) -----
        Produit produit = new Produit(id, nom, description, prix, stock);
        if (id == null) {
            dao.creer(produit);      // nouveau produit : l'id est attribué par le DAO
        } else {
            dao.modifier(produit);   // produit existant
        }
        req.getSession().setAttribute("flash", "Produit « " + nom + " » enregistré.");
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    // Produit correspondant au paramètre id, ou null (id absent, invalide ou inconnu)
    private Produit trouver(String idParam) {
        Long id = parseId(idParam);
        if (id == null) {
            return null;
        }
        return dao.trouverParId(id).orElse(null);
    }

    private static String nettoyer(String s) {
        return (s == null) ? "" : s.trim();
    }

    // Retourne null si l'id est absent ou n'est pas un nombre
    private static Long parseId(String s) {
        try {
            return (s == null) ? null : Long.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}