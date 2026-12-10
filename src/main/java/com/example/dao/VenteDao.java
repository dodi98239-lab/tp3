package com.example.dao;

import java.util.List;

import com.example.model.Vente;

/**
 * Contrat d'accès aux ventes (opérations simples, sans commit ni rollback).
 */
public interface VenteDao {

    // Insère une vente avec le prix unitaire actuel du produit
    void enregistrer(long produitId, int quantite);

    // Nombre de ventes d'un produit (sert à refuser la suppression d'un produit vendu)
    long compterPourProduit(long produitId);

    // Historique (bonus du TP 4) : de la plus récente à la plus ancienne
    List<Vente> historique();
}
