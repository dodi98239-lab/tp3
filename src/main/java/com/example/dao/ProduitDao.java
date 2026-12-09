package com.example.dao;

import java.util.List;
import java.util.Optional;

import com.example.model.Produit;

/**
 * Contrat d'accès aux produits.
 * Le contrôleur ne connaît que cette interface : on peut changer
 * l'implémentation (mémoire, JDBC...) sans toucher au contrôleur.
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
}
