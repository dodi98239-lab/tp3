package com.example.dao;

/**
 * Exception MÉTIER : la quantité demandée dépasse le stock disponible.
 * Ce n'est pas une panne de la base : elle n'hérite donc pas de DonneesException
 * (sinon elle afficherait la page erreur-bd.jsp au lieu d'un message flash).
 */
public class StockInsuffisantException extends RuntimeException {

    public StockInsuffisantException(String message) {
        super(message);
    }
}
