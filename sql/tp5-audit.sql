-- TP 5 (bonus) : table du journal d'audit
-- À exécuter dans phpMyAdmin, base boutique, onglet SQL.
USE boutique;
CREATE TABLE IF NOT EXISTS audit (
 id INT AUTO_INCREMENT PRIMARY KEY,
 message VARCHAR(255) NOT NULL,
 date_audit TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE = InnoDB;
