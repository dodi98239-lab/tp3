package com.example.dao;

import java.util.List;
import java.util.Optional;

import com.example.model.Produit;

/**
 * Contrat d'accès aux produits (opérations simples, sans logique métier
 * ni gestion de transaction : c'est le rôle de la couche service).
 */
public interface ProduitDao {

    List<Produit> trouverTous();

    // motCle et tri peuvent être null
    // tri : "nom" (défaut), "prix", "prix_desc" ou "stock"
    List<Produit> rechercher(String motCle, String tri);

    Optional<Produit> trouverParId(long id);

    // Renvoie le produit avec son id
    Produit creer(Produit produit);

    void modifier(Produit produit);

    void supprimer(long id);

    // TP 5 : diminue le stock ; renvoie false si le stock est insuffisant (rien n'est modifié)
    boolean diminuerStock(long id, int quantite);
}
