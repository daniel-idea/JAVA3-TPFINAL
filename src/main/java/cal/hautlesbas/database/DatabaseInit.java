package cal.hautlesbas.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInit {

    public static void initialiserBase() {
        String createVentesSQL = """
                CREATE TABLE IF NOT EXISTS ventes (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    date_vente DATE NOT NULL,
                    client VARCHAR(255) NOT NULL
                );
                """;

        String createChaussettesSQL = """
                CREATE TABLE IF NOT EXISTS chaussettes (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    taille VARCHAR(20) NOT NULL CHECK (taille IN ('petit', 'medium', 'grand')),
                    couleur VARCHAR(255) NOT NULL,
                    tissu VARCHAR(255) NOT NULL,
                    prix DOUBLE NOT NULL CHECK (prix > 0),
                    vente_id INT NULL,
                    CONSTRAINT fk_chaussette_vente
                        FOREIGN KEY (vente_id) REFERENCES ventes(id)
                        ON DELETE SET NULL
                );
                """;

        try (Connection conn = ConnectionPool.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createVentesSQL);

            stmt.execute(createChaussettesSQL);
            System.out.println("✓ Tables de la base de données initialisées");


        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'initialisation de la base de données", e);
        }
    }
}