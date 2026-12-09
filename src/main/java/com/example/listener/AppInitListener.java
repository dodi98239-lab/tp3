package com.example.listener;

import com.example.dao.ProduitDaoMemoire;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // Un seul DAO pour toute l'application, créé au démarrage.
        // Partie 3 : seule cette ligne changera (ProduitDaoJdbc à la place de ProduitDaoMemoire).
        sce.getServletContext().setAttribute("produitDao", new ProduitDaoMemoire());
    }
}
