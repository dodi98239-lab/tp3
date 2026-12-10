package com.example.web;

import java.io.IOException;

import com.example.service.RegleMetierException;
import com.example.service.VenteService;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Vente directe d'un produit : passe par VenteService (transaction gérée par le conteneur).
 */
@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @EJB
    private VenteService venteService;

    // GET /ventes : historique des ventes (bonus du TP 4)
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("ventes", venteService.historique());
        req.getRequestDispatcher("/WEB-INF/views/ventes/list.jsp").forward(req, resp);
    }

    // POST /ventes : vente directe
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // ----- Contrôle de format -----
        Long produitId = parseLong(req.getParameter("produitId"));
        Long quantite = parseLong(req.getParameter("quantite"));
        if (produitId == null || quantite == null || quantite <= 0 || quantite > Integer.MAX_VALUE) {
            req.getSession().setAttribute("flashErreur", "Quantité invalide : entrez un nombre entier supérieur à 0.");
            resp.sendRedirect(req.getContextPath() + "/produits");
            return;
        }

        // ----- Vente : règles métier et transaction dans le service -----
        try {
            venteService.vendre(produitId, quantite.intValue());
            req.getSession().setAttribute("flash", "Vente enregistrée (" + quantite + " unité(s)).");
        } catch (RegleMetierException e) {
            // StockInsuffisantException est une RegleMetierException
            req.getSession().setAttribute("flashErreur", e.getMessage());
        }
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
