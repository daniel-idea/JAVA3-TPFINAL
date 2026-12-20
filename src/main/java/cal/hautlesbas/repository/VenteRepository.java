package cal.hautlesbas.repository;

import cal.hautlesbas.database.ConnectionPool;
import cal.hautlesbas.objects.Chaussette;
import cal.hautlesbas.objects.Vente;

import java.sql.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class VenteRepository {

    public Vente newVente(String client, Set<Integer> chaussetteId) throws SQLException {

        String insertVente = "INSERT INTO ventes (date_vente, client) VALUES (?, ?)";
        String UpdateChaussette = "UPDATE chaussettes SET vente_id = ? WHERE id = ? AND vente_id IS NULL";


        LocalDate aujourdhui = LocalDate.now();

        try (Connection conn = ConnectionPool.getConnection()) {
            conn.setAutoCommit(false); // Début de la transaction

            try {
                // on créer la vente en premier
                int venteId;

                try (PreparedStatement stmt = conn.prepareStatement(insertVente, Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setDate(1, java.sql.Date.valueOf(aujourdhui));
                    stmt.setString(2, client);

                    stmt.executeUpdate();

                    try (ResultSet rs = stmt.getGeneratedKeys()) {

                        if (!rs.next()) {

                            throw new SQLException("Impossible de récupérer l'id de la vente.");

                        }
                        venteId = rs.getInt(1);
                    }
                }

                // On associe chaque chaussette si dispo
                try (PreparedStatement stmt = conn.prepareStatement(UpdateChaussette)) {

                    for (int chaussetteIds: chaussetteId) {
                        stmt.setInt(1, venteId);


                        stmt.setInt(2, chaussetteIds);

                        int lignesModifiees = stmt.executeUpdate();

                        if (lignesModifiees == 0) {
                            throw new IllegalStateException(
                                    "La chaussette id=" + chaussetteIds + " n'existe pas ou est déjà vendue."
                            );
                        }
                    }
                }

                conn.commit(); // SI tout good on valide

                Set<Chaussette> chaussettes = chargerChaussettesParVente(venteId);
                return new Vente(venteId, aujourdhui, client, chaussettes);

            } catch (Exception error) {
                conn.rollback(); // si erreur on revient et on cancel
                throw error;

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }




    private Set<Chaussette> chargerChaussettesParVente(int venteId) throws SQLException {
        String sql = "SELECT id, taille, couleur, tissu, prix FROM chaussettes WHERE vente_id = ?";
        Set<Chaussette> chaussettes = new HashSet<>();

        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, venteId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    chaussettes.add(new Chaussette(
                            rs.getInt("id"),
                            rs.getString("taille"),
                            rs.getString("couleur"),
                            rs.getString("tissu"),
                            rs.getDouble("prix")
                    ));
                }
            }
        }
        return chaussettes;
    }


}
