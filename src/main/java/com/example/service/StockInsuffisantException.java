package com.example.service;

/**
 * Refus métier : la quantité demandée dépasse le stock disponible.
 * Hérite de RegleMetierException, donc aussi de @ApplicationException(rollback = true).
 */
public class StockInsuffisantException extends RegleMetierException {

    private static final long serialVersionUID = 1L;

    public StockInsuffisantException(String message) {
        super(message);
    }
}
