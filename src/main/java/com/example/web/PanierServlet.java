package com.example.web;

import java.io.IOException;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import com.example.service.PanierService;
import com.example.service.RegleMetierException;

import jakarta.ejb.NoSuchEJBException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Panier de l'utilisateur connecté.
 * PAS de @EJB sur un champ : la servlet est UNE instance partagée par tous les
 * utilisateurs, ils auraient donc tous le même panier. On récupère un PanierService
 * par recherche JNDI, UNE fois par utilisateur, et on le range dans SA session HTTP.
 */
@WebServlet("/panier")
public class PanierServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String ATTRIBUT_PANIER = "panier";
    private static final String VUE = "/WEB-INF/views/panier.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            PanierService panier = getPanier(req.getSession());
            req.setAttribute("lignes", panier.getLignes());
            req.setAttribute("total", panier.getTotal());
            req.getRequestDispatcher(VUE).forward(req, resp);
        } catch (NoSuchEJBException e) {
            panierExpire(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String action = req.getParameter("action");
        String retour = "/panier";

        try {
            PanierService panier = getPanier(session);

            if ("ajouter".equals(action)) {
                retour = "/produits";   // on reste sur le catalogue après un ajout
                Long produitId = parseLong(req.getParameter("produitId"));
                Long quantite = parseLong(req.getParameter("quantite"));
                if (produitId == null || quantite == null || quantite <= 0 || quantite > Integer.MAX_VALUE) {
                    session.setAttribute("flashErreur", "Quantité invalide : entrez un nombre entier supérieur à 0.");
                } else {
                    panier.ajouter(produitId, quantite.intValue());
                    session.setAttribute("flash", "Produit ajouté au panier (" + quantite + ").");
                }

            } else if ("retirer".equals(action)) {
                Long produitId = parseLong(req.getParameter("produitId"));
                if (produitId != null) {
                    panier.retirer(produitId);
                    session.setAttribute("flash", "Produit retiré du panier.");
                }

            } else if ("commander".equals(action)) {
                panier.commander();                       // @Remove : le bean est détruit
                session.removeAttribute(ATTRIBUT_PANIER); // le prochain accès créera un panier neuf
                session.setAttribute("flash", "Commande validée. Merci !");
                retour = "/produits";
            }
        } catch (RegleMetierException e) {
            // Refus métier : la transaction est annulée, le panier est conservé (retainIfException)
            session.setAttribute("flashErreur", e.getMessage());
        } catch (NoSuchEJBException e) {
            panierExpire(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + retour);
    }

    /** Le panier de CET utilisateur : créé par JNDI au premier accès, puis lu dans la session. */
    private PanierService getPanier(HttpSession session) throws ServletException {
        PanierService panier = (PanierService) session.getAttribute(ATTRIBUT_PANIER);
        if (panier == null) {
            try {
                // Chaque lookup d'un @Stateful renvoie une NOUVELLE instance
                panier = (PanierService) new InitialContext().lookup("java:module/PanierService");
            } catch (NamingException e) {
                throw new ServletException("Impossible d'obtenir le panier", e);
            }
            session.setAttribute(ATTRIBUT_PANIER, panier);
        }
        return panier;
    }

    // Panier détruit par le conteneur (inactif plus de 20 minutes) : on repart d'un panier neuf
    private void panierExpire(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        session.removeAttribute(ATTRIBUT_PANIER);
        session.setAttribute("flashErreur", "Votre panier a expiré après 20 minutes d'inactivité.");
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    private static Long parseLong(String s) {
        try {
            return (s == null) ? null : Long.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
