package cal.hautlesbas.repository;

import cal.hautlesbas.objects.Chaussette;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ChaussetteRepository {

    private final DataSource dataSource;

    public ChaussetteRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Chaussette ajouter(Chaussette chaussette) throws SQLException {

        String sql = "INSERT INTO chaussettes (taille, couleur, tissu, prix) VALUES (?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();

             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, chaussette.getTaille());

            stmt.setString(2, chaussette.getCouleur());

            stmt.setString(3, chaussette.getTissu());

            stmt.setDouble(4, chaussette.getPrix());
            stmt.executeUpdate();

            // on récupère l'id choisi par la BD dcp..
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                rs.next();


                chaussette.setId(rs.getInt(1));
            }

            return chaussette;
        }
    }

    // ca renvoie false si la chaussette n'existe pas.. ici
    public boolean modifier(Chaussette chaussette) throws SQLException {
        String sql = "UPDATE chaussettes SET taille = ?, couleur = ?, tissu = ?, prix = ? " + "WHERE id = ? AND vente_id IS NULL";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, chaussette.getTaille());
            stmt.setString(2, chaussette.getCouleur());
            stmt.setString(3, chaussette.getTissu());
            stmt.setDouble(4, chaussette.getPrix());
            stmt.setInt(5, chaussette.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    // pareil ici dcp..
    public boolean supprimer(int id) throws SQLException {
        String sql = "DELETE FROM chaussettes WHERE id = ? AND vente_id IS NULL";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;
        }
    }

    public List<Chaussette> listerDisponibles() throws SQLException {


        String sql = "SELECT id, taille, couleur, tissu, prix FROM chaussettes " + "WHERE vente_id IS NULL ORDER BY id";

        List<Chaussette> chaussettes = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();


             PreparedStatement stmt = conn.prepareStatement(sql);



             ResultSet rs = stmt.executeQuery()) {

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

        return chaussettes;
    }
}