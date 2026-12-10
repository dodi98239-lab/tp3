package com.example.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.sql.DataSource;

import com.example.dao.DonneesException;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;

/**
 * Bonus : journal d'audit.
 * REQUIRES_NEW : journaliser() s'exécute dans une NOUVELLE transaction, indépendante
 * de celle de l'appelant. Si la commande est annulée (rollback), la ligne d'audit
 * est quand même validée : la trace reste.
 */
@Stateless
public class AuditService {

    private static final String SQL = "INSERT INTO audit (message) VALUES (?)";

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void journaliser(String message) {
        String texte = (message.length() > 255) ? message.substring(0, 255) : message;
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(SQL)) {
            ps.setString(1, texte);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de l'écriture du journal d'audit", e);
        }
    }
}
