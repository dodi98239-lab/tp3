package com.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.model.Produit;

/**
 * Implémentation JDBC : les produits sont stockés dans MySQL.
 * Règles : PreparedStatement pour toute valeur, try-with-resources partout,
 * colonnes nommées (pas de SELECT *), chaque SQLException enveloppée.
 */
public class ProduitDaoJdbc implements ProduitDao {

    private static final String COLONNES = "id, nom, description, prix, stock";

    // Liste blanche pour le tri : un ? ne peut pas remplacer un nom de colonne,
    // donc on n'insère dans le SQL QUE des valeurs écrites ici, jamais la saisie.
    private static final Map<String, String> ORDRES = Map.of(
            "nom", "nom",
            "prix", "prix",
            "prix_desc", "prix DESC",
            "stock", "stock");

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String mot = (motCle == null) ? "" : motCle.trim();
        String ordre = ORDRES.getOrDefault(tri, "nom");   // valeur inconnue => tri par nom
        String sql = "SELECT " + COLONNES + " FROM produit WHERE nom LIKE ? ORDER BY " + ordre + ", id";

        List<Produit> produits = new ArrayList<>();
        try (Connection cnx = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, "%" + mot + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produits.add(versProduit(rs));
                }
            }
            return produits;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche des produits", e);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        String sql = "SELECT " + COLONNES + " FROM produit WHERE id = ?";
        try (Connection cnx = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versProduit(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la lecture du produit " + id, e);
        }
    }

    @Override
    public Produit creer(Produit produit) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
        try (Connection cnx = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.executeUpdate();

            // Récupérer l'id AUTO_INCREMENT généré par MySQL
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    produit.setId(cles.getLong(1));
                }
            }
            return produit;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la création du produit", e);
        }
    }

    @Override
    public void modifier(Produit produit) {
        String sql = "UPDATE produit SET nom = ?, description = ?, prix = ?, stock = ? WHERE id = ?";
        try (Connection cnx = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());
            if (ps.executeUpdate() == 0) {
                throw new DonneesException("Produit introuvable : id " + produit.getId());
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la modification du produit", e);
        }
    }

    @Override
    public void supprimer(long id) {
        String sql = "DELETE FROM produit WHERE id = ?";
        try (Connection cnx = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Clé étrangère : le produit apparaît dans la table vente
            if (e instanceof SQLIntegrityConstraintViolationException
                    || (e.getSQLState() != null && e.getSQLState().startsWith("23"))) {
                throw new ContrainteException("Ce produit a déjà été vendu : il ne peut pas être supprimé.", e);
            }
            throw new DonneesException("Erreur lors de la suppression du produit", e);
        }
    }

    // Transforme la ligne courante du ResultSet en objet Produit
    private Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getBigDecimal("prix"),
                rs.getInt("stock"));
    }
}
