package com.example.dao;

import java.util.List;

import com.example.model.Vente;

/**
 * Contrat d'accès aux ventes.
 */
public interface VenteDao {

    /**
     * Vend une quantité d'un produit : diminue le stock ET enregistre la vente,
     * les deux réussissent ou échouent ensemble (transaction).
     * @throws StockInsuffisantException si le stock ne suffit pas
     */
    void vendre(long produitId, int quantite);

    /** Bonus : toutes les ventes, de la plus récente à la plus ancienne. */
    List<Vente> historique();
}
