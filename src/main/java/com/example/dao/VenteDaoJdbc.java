package com.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import com.example.model.Vente;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * DAO JDBC des ventes, bean CDI. Aucune gestion de transaction :
 * la connexion de la DataSource JTA rejoint la transaction de l'EJB appelant.
 */
@ApplicationScoped
public class VenteDaoJdbc implements VenteDao {

    // Le prix unitaire est recopié depuis produit dans la même requête
    private static final String SQL_ENREGISTRER =
            "INSERT INTO vente (produit_id, quantite, prix_unitaire) "
            + "SELECT id, ?, prix FROM produit WHERE id = ?";
    private static final String SQL_COMPTER =
            "SELECT COUNT(*) FROM vente WHERE produit_id = ?";
    private static final String SQL_HISTORIQUE =
            "SELECT v.id, v.date_vente, p.nom, v.quantite, v.prix_unitaire "
            + "FROM vente v JOIN produit p ON p.id = v.produit_id "
            + "ORDER BY v.date_vente DESC, v.id DESC";

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    @Override
    public void enregistrer(long produitId, int quantite) {
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(SQL_ENREGISTRER)) {
            ps.setInt(1, quantite);
            ps.setLong(2, produitId);
            if (ps.executeUpdate() == 0) {
                throw new DonneesException("Produit introuvable : id " + produitId);
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de l'enregistrement de la vente", e);
        }
    }

    @Override
    public long compterPourProduit(long produitId) {
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(SQL_COMPTER)) {
            ps.setLong(1, produitId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors du comptage des ventes", e);
        }
    }

    @Override
    public List<Vente> historique() {
        List<Vente> ventes = new ArrayList<>();
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(SQL_HISTORIQUE);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ventes.add(new Vente(
                        rs.getLong("id"),
                        rs.getTimestamp("date_vente"),
                        rs.getString("nom"),
                        rs.getInt("quantite"),
                        rs.getBigDecimal("prix_unitaire")));
            }
            return ventes;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la lecture de l'historique des ventes", e);
        }
    }
}
