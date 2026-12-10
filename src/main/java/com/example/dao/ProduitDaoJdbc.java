package com.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.sql.DataSource;

import com.example.model.Produit;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * DAO JDBC des produits, bean CDI créé et injecté par le conteneur.
 * Les connexions viennent de la DataSource du serveur (JTA) : elles participent
 * automatiquement à la transaction de l'EJB appelant. Aucun commit / rollback ici.
 */
@ApplicationScoped
public class ProduitDaoJdbc implements ProduitDao {

    private static final String COLONNES = "id, nom, description, prix, stock";

    // Liste blanche pour le tri : un ? ne peut pas remplacer un nom de colonne
    private static final Map<String, String> ORDRES = Map.of(
            "nom", "nom",
            "prix", "prix",
            "prix_desc", "prix DESC",
            "stock", "stock");

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String mot = (motCle == null) ? "" : motCle.trim();
        String ordre = ORDRES.getOrDefault(tri, "nom");
        String sql = "SELECT " + COLONNES + " FROM produit WHERE nom LIKE ? ORDER BY " + ordre + ", id";

        List<Produit> produits = new ArrayList<>();
        try (Connection cnx = dataSource.getConnection();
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
        try (Connection cnx = dataSource.getConnection();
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
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.executeUpdate();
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
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la modification du produit", e);
        }
    }

    @Override
    public void supprimer(long id) {
        String sql = "DELETE FROM produit WHERE id = ?";
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la suppression du produit", e);
        }
    }

    @Override
    public boolean diminuerStock(long id, int quantite) {
        // "AND stock >= ?" : la mise à jour n'a lieu que si le stock suffit
        String sql = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setLong(2, id);
            ps.setInt(3, quantite);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la mise à jour du stock", e);
        }
    }

    private Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getBigDecimal("prix"),
                rs.getInt("stock"));
    }
}
