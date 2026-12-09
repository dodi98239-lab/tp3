package com.example.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.example.model.Produit;

/**
 * Implémentation en mémoire (l'ancienne classe ProduitDAO du TP 3).
 * Les données sont perdues à chaque redémarrage de Tomcat.
 */
public class ProduitDaoMemoire implements ProduitDao {

    // Structures thread-safe : plusieurs requêtes arrivent en parallèle
    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDaoMemoire() {
        creer(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));
        creer(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));
        creer(new Produit(null, "Clavier", "Clavier mécanique", new BigDecimal("249.00"), 12));
        creer(new Produit(null, "Écran", "Écran 24 pouces", new BigDecimal("1490.00"), 0));
    }

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        List<Produit> resultat = new ArrayList<>();
        String mot = (motCle == null) ? "" : motCle.trim().toLowerCase();

        // 1) Filtrer : le nom contient le mot-clé (sans tenir compte des majuscules)
        for (Produit p : produits.values()) {
            if (mot.isEmpty() || p.getNom().toLowerCase().contains(mot)) {
                resultat.add(p);
            }
        }

        // 2) Trier
        resultat.sort(comparateur(tri));
        return resultat;
    }

    // Choisit l'ordre de tri ; toute valeur inconnue (ou null) => tri par nom
    private static Comparator<Produit> comparateur(String tri) {
        Comparator<Produit> parNom =
                Comparator.comparing(Produit::getNom, String.CASE_INSENSITIVE_ORDER);

        if ("prix".equals(tri)) {
            return Comparator.comparing(Produit::getPrix);
        } else if ("prix_desc".equals(tri)) {
            return Comparator.comparing(Produit::getPrix).reversed();
        } else if ("stock".equals(tri)) {
            return Comparator.comparingInt(Produit::getStock);
        } else {
            return parNom;
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        produit.setId(sequence.incrementAndGet());
        produits.put(produit.getId(), produit);
        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        if (produit.getId() == null || !produits.containsKey(produit.getId())) {
            throw new DonneesException("Produit introuvable : id " + produit.getId());
        }
        produits.put(produit.getId(), produit);
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }
}
