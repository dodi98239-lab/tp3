package com.example.web;

import java.io.IOException;

import com.example.dao.ProduitDao;
import com.example.dao.StockInsuffisantException;
import com.example.dao.VenteDao;
import com.example.model.Produit;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private ProduitDao produitDao;
    private VenteDao venteDao;

    @Override
    public void init() {
        // Les DAO créés par AppInitListener
        produitDao = (ProduitDao) getServletContext().getAttribute("produitDao");
        venteDao = (VenteDao) getServletContext().getAttribute("venteDao");
    }

    // Bonus : GET /ventes affiche l'historique des ventes
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("ventes", venteDao.historique());
        req.getRequestDispatcher("/WEB-INF/views/ventes/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // ----- Le produit doit exister -----
        Long produitId = parseLong(req.getParameter("produitId"));
        Produit produit = (produitId == null) ? null : produitDao.trouverParId(produitId).orElse(null);
        if (produit == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // ----- Validation de la quantité : entier strictement positif -----
        Long quantite = parseLong(req.getParameter("quantite"));
        if (quantite == null || quantite <= 0 || quantite > Integer.MAX_VALUE) {
            req.getSession().setAttribute("flashErreur", "Quantité invalide : entrez un nombre entier supérieur à 0.");
            resp.sendRedirect(req.getContextPath() + "/produits");
            return;
        }

        // ----- Vente (transaction dans le DAO), message flash, redirect (PRG) -----
        try {
            venteDao.vendre(produitId, quantite.intValue());
            req.getSession().setAttribute("flash",
                    "Vente enregistrée : " + quantite + " × « " + produit.getNom() + " ».");
        } catch (StockInsuffisantException e) {
            req.getSession().setAttribute("flashErreur",
                    "Stock insuffisant pour « " + produit.getNom() + " » (stock actuel : " + produit.getStock() + ").");
        }
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    // null si absent ou pas un nombre
    private static Long parseLong(String s) {
        try {
            return (s == null) ? null : Long.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
