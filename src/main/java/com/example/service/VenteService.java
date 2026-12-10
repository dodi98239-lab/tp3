package com.example.service;

import java.util.List;

import com.example.dao.ProduitDao;
import com.example.dao.VenteDao;
import com.example.model.Produit;
import com.example.model.Vente;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

/**
 * Service de vente : EJB sans état, transaction DÉCLARATIVE.
 * Plus de setAutoCommit / commit / rollback : le conteneur démarre la transaction
 * à l'entrée de vendre(), la valide à la sortie normale, et l'annule si une
 * RegleMetierException (rollback = true) ou une exception système est levée.
 */
@Stateless
public class VenteService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public void vendre(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité doit être strictement positive.");
        }
        Produit produit = produitDao.trouverParId(produitId)
                .orElseThrow(() -> new RegleMetierException("Produit introuvable : id " + produitId));

        // 1) Diminuer le stock (false = stock insuffisant, rien n'a été modifié)
        if (!produitDao.diminuerStock(produitId, quantite)) {
            throw new StockInsuffisantException("Stock insuffisant pour « " + produit.getNom()
                    + " » : " + quantite + " demandé(s), " + produit.getStock() + " en stock.");
        }
        // 2) Enregistrer la vente avec le prix du moment
        venteDao.enregistrer(produitId, quantite);
    }

    public List<Vente> historique() {
        return venteDao.historique();
    }
}
