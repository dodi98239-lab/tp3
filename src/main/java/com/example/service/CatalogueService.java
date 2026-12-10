package com.example.service;

import java.util.List;
import java.util.Optional;

import com.example.dao.ProduitDao;
import com.example.dao.VenteDao;
import com.example.model.Produit;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

/**
 * Service catalogue : EJB sans état.
 * Chaque méthode publique s'exécute dans une transaction gérée par le conteneur
 * (REQUIRED par défaut) : aucun commit / rollback à écrire.
 */
@Stateless
public class CatalogueService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public List<Produit> lister(String motCle, String tri) {
        return produitDao.rechercher(motCle, tri);
    }

    public Optional<Produit> trouver(long id) {
        return produitDao.trouverParId(id);
    }

    /** Création si l'id est null, modification sinon. */
    public Produit enregistrer(Produit produit) {
        if (produit.getId() == null) {
            return produitDao.creer(produit);
        }
        if (produitDao.trouverParId(produit.getId()).isEmpty()) {
            throw new RegleMetierException("Produit introuvable : id " + produit.getId());
        }
        produitDao.modifier(produit);
        return produit;
    }

    /** Refusé si le produit a déjà été vendu (vérifié AVANT de supprimer). */
    public void supprimer(long id) {
        Produit produit = produitDao.trouverParId(id)
                .orElseThrow(() -> new RegleMetierException("Produit introuvable : id " + id));
        if (venteDao.compterPourProduit(id) > 0) {
            throw new RegleMetierException(
                    "Impossible de supprimer « " + produit.getNom() + " » : ce produit a déjà été vendu.");
        }
        produitDao.supprimer(id);
    }
}
