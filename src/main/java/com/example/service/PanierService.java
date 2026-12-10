package com.example.service;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import com.example.model.Produit;

import jakarta.ejb.EJB;
import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;
import jakarta.ejb.StatefulTimeout;

/**
 * Panier : EJB AVEC état (une instance par utilisateur).
 * Le conteneur conserve ses champs entre deux appels du même client.
 * Sérialisable : le conteneur peut le « passiver » (l'écrire sur disque) s'il est inactif.
 */
@Stateful
@StatefulTimeout(value = 20, unit = TimeUnit.MINUTES)   // bonus : panier inactif détruit après 20 min
public class PanierService implements Serializable {

    private static final long serialVersionUID = 1L;

    // id du produit -> quantité (ordre d'ajout conservé)
    private final Map<Long, Integer> lignes = new LinkedHashMap<>();

    @EJB
    private CatalogueService catalogue;

    @EJB
    private VenteService venteService;

    @EJB
    private AuditService audit;

    public void ajouter(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité doit être strictement positive.");
        }
        if (catalogue.trouver(produitId).isEmpty()) {
            throw new RegleMetierException("Produit introuvable : id " + produitId);
        }
        lignes.merge(produitId, quantite, Integer::sum);   // ajoute à la quantité existante
    }

    public void retirer(long produitId) {
        lignes.remove(produitId);
    }

    /** Lignes avec les informations à jour des produits (prix actuel). */
    public List<LignePanier> getLignes() {
        List<LignePanier> resultat = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : lignes.entrySet()) {
            Optional<Produit> produit = catalogue.trouver(e.getKey());
            produit.ifPresent(p -> resultat.add(new LignePanier(p, e.getValue())));
        }
        return resultat;
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (LignePanier ligne : getLignes()) {
            total = total.add(ligne.getSousTotal());
        }
        return total;
    }

    public boolean isVide() {
        return lignes.isEmpty();
    }

    /**
     * Vend toutes les lignes en UNE SEULE transaction (REQUIRED par défaut) :
     * chaque appel à venteService.vendre() rejoint cette transaction.
     * Si une ligne échoue (StockInsuffisantException, rollback = true), TOUT est annulé.
     * @Remove : le bean est détruit après une commande réussie.
     * retainIfException = true : en cas d'exception métier, le panier est CONSERVÉ.
     */
    @Remove(retainIfException = true)
    public void commander() {
        if (lignes.isEmpty()) {
            throw new RegleMetierException("Le panier est vide.");
        }
        String resume = lignes.toString();   // ex. {2=1, 3=50} : id produit = quantité
        try {
            for (Map.Entry<Long, Integer> e : lignes.entrySet()) {
                venteService.vendre(e.getKey(), e.getValue());
            }
            audit.journaliser("Commande réussie " + resume);
        } catch (RegleMetierException e) {
            // REQUIRES_NEW : cette trace est validée même si la commande est annulée
            audit.journaliser("Commande refusée " + resume + " : " + e.getMessage());
            throw e;
        }
        lignes.clear();
    }
}
