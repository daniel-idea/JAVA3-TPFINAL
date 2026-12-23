package cal.hautlesbas.repository;

import cal.hautlesbas.objects.Chaussette;
import cal.hautlesbas.objects.Vente;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

public class VenteRepository {

    private final DataSource dataSource;

    public VenteRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Vente newVente(String client, Set<Integer> chaussetteIds) throws SQLException {

        String sql = "INSERT INTO ventes (date_vente, client) VALUES (?, ?)";


        try (Connection conn = dataSource.getConnection()) {

            conn.setAutoCommit(false); // début de la transaction


            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                stmt.setObject(1, LocalDate.now());

                stmt.setString(2, client);

                stmt.executeUpdate();


                int venteId;

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    rs.next();

                    venteId = rs.getInt(1);
                }

                associerChaussettes(conn, venteId, chaussetteIds);
                Vente vente = trouverVente(conn, venteId);

                conn.commit(); // tout est good, on valide

               return vente;



            } catch (Exception e) {
                conn.rollback(); // une err, on cancel tout
                throw e;
            }
        }
    }

    public Vente ajouterChaussettes(int venteId, Set<Integer> chaussetteIds) throws SQLException {

        try (Connection conn = dataSource.getConnection()) {

            conn.setAutoCommit(false);

            try {

                trouverVente(conn, venteId); // lance une err si la vente n'existe pas

                associerChaussettes(conn, venteId, chaussetteIds);



                Vente vente = trouverVente(conn, venteId);

                conn.commit();

                return vente;

            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }


    // renvoie false si la vente n'existe pas
    public boolean supprimer(int id) throws SQLException {
        String sql = "DELETE FROM ventes WHERE id = ?";

        try (Connection conn = dataSource.getConnection();


             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;
        }
    }

    public List<Vente> listerToutes() throws SQLException {


        String sql = "SELECT id FROM ventes ORDER BY id";


        List<Vente> ventes = new ArrayList<>();



        try (Connection conn = dataSource.getConnection();

             PreparedStatement stmt = conn.prepareStatement(sql);

             ResultSet rs = stmt.executeQuery()) {



            while (rs.next()) {

                ventes.add(trouverVente(conn, rs.getInt("id")));

            }
        }

        return ventes;
    }

    private Vente trouverVente(Connection conn, int id) throws SQLException {

        String sql = "SELECT date_vente, client FROM ventes WHERE id = ?";


        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);




            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {


                    throw new NoSuchElementException("La vente id=" + id + " n'existe pas.");

                }

                // on en gros ici on transforme en objet vente ca...dcp
                return new Vente(id, rs.getObject("date_vente", LocalDate.class), rs.getString("client"), chargerChaussettes(conn, id)


                );
            }
        }
    }

    private void associerChaussettes(Connection conn, int venteId, Set<Integer> chaussetteIds) throws SQLException {


        String sql = "UPDATE chaussettes SET vente_id = ? WHERE id = ? AND vente_id IS NULL";



        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int chaussetteId : chaussetteIds) {

                stmt.setInt(1, venteId);

                stmt.setInt(2, chaussetteId);


                if (stmt.executeUpdate() == 0) {

                    throw new IllegalStateException("La chaussette id=" + chaussetteId + " n'existe pas ou est déjà vendue.");

                }

            }

        }

    }

    private Set<Chaussette> chargerChaussettes(Connection conn, int venteId) throws SQLException {


        String sql = "SELECT id, taille, couleur, tissu, prix FROM chaussettes WHERE vente_id = ? ORDER BY id";


        Set<Chaussette> chaussettes = new LinkedHashSet<>(); // gars en ordre les ID ici..

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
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