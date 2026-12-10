package com.example.listener;

import com.example.dao.ProduitDaoJdbc;
import com.example.dao.VenteDaoJdbc;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // Un seul DAO de chaque sorte pour toute l'application, créé au démarrage.
        // Partie 3 : ProduitDaoJdbc à la place de ProduitDaoMemoire (une seule ligne changée).
        sce.getServletContext().setAttribute("produitDao", new ProduitDaoJdbc());
        // Partie 4 : DAO des ventes
        sce.getServletContext().setAttribute("venteDao", new VenteDaoJdbc());
    }
}
