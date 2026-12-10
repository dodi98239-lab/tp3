package com.example.dao;

/**
 * Violation d'une contrainte de la base (ex. clé étrangère :
 * supprimer un produit qui a déjà été vendu).
 * Le contrôleur la transforme en message flash compréhensible.
 */
public class ContrainteException extends DonneesException {

    public ContrainteException(String message, Throwable cause) {
        super(message, cause);
    }
}
