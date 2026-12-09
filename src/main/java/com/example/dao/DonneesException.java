package com.example.dao;

/**
 * Erreur d'accès aux données.
 * Exception NON vérifiée (RuntimeException) : le contrôleur n'est pas obligé
 * d'écrire des try/catch partout. On peut lui passer la cause d'origine
 * (par exemple une SQLException au TP 4, partie 3).
 */
public class DonneesException extends RuntimeException {

    public DonneesException(String message) {
        super(message);
    }

    public DonneesException(String message, Throwable cause) {
        super(message, cause);
    }
}
