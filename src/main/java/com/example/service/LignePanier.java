package com.example.service;

import java.io.Serializable;
import java.math.BigDecimal;

import com.example.model.Produit;

/**
 * Une ligne du panier : produit, quantité, sous-total.
 */
public class LignePanier implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Produit produit;
    private final int quantite;

    public LignePanier(Produit produit, int quantite) {
        this.produit = produit;
        this.quantite = quantite;
    }

    public Produit getProduit() { return produit; }
    public int getQuantite() { return quantite; }

    // ${ligne.sousTotal} dans la JSP appelle getSousTotal()
    public BigDecimal getSousTotal() {
        return produit.getPrix().multiply(BigDecimal.valueOf(quantite));
    }
}
