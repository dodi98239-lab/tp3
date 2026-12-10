package com.example.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.example.model.Vente;

/**
 * Vente avec transaction : une seule connexion, setAutoCommit(false),
 * puis commit() si tout a réussi, rollback() sinon.
 */
public class VenteDaoJdbc implements VenteDao {

    private static final String SQL_PRIX =
            "SELECT prix FROM produit WHERE id = ? FOR UPDATE";
    // Le "AND stock >= ?" garantit qu'on ne descend jamais sous 0
    private static final String SQL_STOCK =
            "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
    private static final String SQL_VENTE =
            "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";

    // Bonus : une seule requête avec jointure pour avoir le nom du produit
    private static final String SQL_HISTORIQUE =
            "SELECT v.id, v.date_vente, p.nom, v.quantite, v.prix_unitaire "
            + "FROM vente v JOIN produit p ON p.id = v.produit_id "
            + "ORDER BY v.date_vente DESC, v.id DESC";

    @Override
    public void vendre(long produitId, int quantite) {
        try (Connection cnx = FabriqueConnexion.getConnexion()) {
            cnx.setAutoCommit(false);              // début de la transaction
            try {
                // 1) Prix unitaire au moment de la vente (FOR UPDATE : verrouille la ligne)
                BigDecimal prixUnitaire;
                try (PreparedStatement ps = cnx.prepareStatement(SQL_PRIX)) {
                    ps.setLong(1, produitId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new DonneesException("Produit introuvable : id " + produitId);
                        }
                        prixUnitaire = rs.getBigDecimal("prix");
                    }
                }

                // 2) Diminuer le stock, seulement s'il est suffisant
                try (PreparedStatement ps = cnx.prepareStatement(SQL_STOCK)) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);
                    if (ps.executeUpdate() == 0) {
                        throw new StockInsuffisantException("Stock insuffisant pour vendre " + quantite + " unité(s).");
                    }
                }

                // 3) Enregistrer la vente avec le prix du moment
                try (PreparedStatement ps = cnx.prepareStatement(SQL_VENTE)) {
                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setBigDecimal(3, prixUnitaire);
                    ps.executeUpdate();
                }

                cnx.commit();                      // les 2 écritures sont validées ensemble
            } catch (SQLException | RuntimeException e) {
                cnx.rollback();                    // on annule TOUT ce qui a été fait
                throw e;
            } finally {
                cnx.setAutoCommit(true);           // remet la connexion dans son état normal
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la vente du produit " + produitId, e);
        }
    }

    @Override
    public List<Vente> historique() {
        List<Vente> ventes = new ArrayList<>();
        try (Connection cnx = FabriqueConnexion.getConnexion();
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
