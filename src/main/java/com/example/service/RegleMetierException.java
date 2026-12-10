package com.example.service;

import jakarta.ejb.ApplicationException;

/**
 * Refus métier (produit déjà vendu, quantité invalide, panier vide...).
 * Non vérifiée (RuntimeException) et annotée @ApplicationException(rollback = true) :
 *  - le conteneur la transmet TELLE QUELLE à l'appelant (pas d'EJBException) ;
 *  - la transaction en cours est annulée (rollback).
 * inherited = true (valeur par défaut) : les sous-classes ont le même comportement.
 */
@ApplicationException(rollback = true)
public class RegleMetierException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegleMetierException(String message) {
        super(message);
    }
}
