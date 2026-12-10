package com.example.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fabrique de connexions JDBC.
 * Lit db.properties une seule fois (au chargement de la classe),
 * puis fournit une NOUVELLE connexion à chaque appel.
 * C'est la seule classe qui sait OÙ est la base : pour passer à un pool
 * de connexions (bonus), seule cette classe changera.
 */
public final class FabriqueConnexion {

    private static final String URL;
    private static final String UTILISATEUR;
    private static final String MOT_DE_PASSE;

    static {
        Properties props = new Properties();
        try (InputStream in = FabriqueConnexion.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("Fichier db.properties introuvable dans src/main/resources");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire db.properties", e);
        }
        URL = props.getProperty("db.url");
        UTILISATEUR = props.getProperty("db.utilisateur");
        MOT_DE_PASSE = props.getProperty("db.motDePasse");

        // Dans Tomcat, on charge explicitement le pilote (le pilote est dans WEB-INF/lib)
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Pilote MySQL absent : vérifiez le pom.xml", e);
        }
    }

    private FabriqueConnexion() {
        // classe utilitaire : pas d'instance
    }

    /** Ouvre une nouvelle connexion : à fermer avec try-with-resources. */
    public static Connection getConnexion() throws SQLException {
        return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
    }
}
