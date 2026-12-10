package com.example.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Une ligne de l'historique des ventes (bonus) :
 * données de la table vente + nom du produit (jointure).
 */
public class Vente {
    private long id;
    private Date dateVente;
    private String nomProduit;
    private int quantite;
    private BigDecimal prixUnitaire;

    public Vente(long id, Date dateVente, String nomProduit, int quantite, BigDecimal prixUnitaire) {
        this.id = id;
        this.dateVente = dateVente;
        this.nomProduit = nomProduit;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
    }

    public long getId() { return id; }
    public Date getDateVente() { return dateVente; }
    public String getNomProduit() { return nomProduit; }
    public int getQuantite() { return quantite; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }

    // Total calculé : ${v.total} dans la JSP appelle getTotal()
    public BigDecimal getTotal() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }
}
