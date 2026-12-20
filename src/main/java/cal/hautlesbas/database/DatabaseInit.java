package cal.hautlesbas.database;

public class DatabaseInit {

    private static final String URL = "jdbc:h2:./data/hackathonDB";
    private static final String USER = "test1User";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("org.h2.driver");

            initialiserBase();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private static void initialiserBase() {
        String creationTableSQL = "CREATE TABLE IF NOT EXISTS chaussettes ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "nomHackathon VARCHAR(255) NOT NULL,"
                + "dateHackathon VARCHAR(50) NOT NULL,"
                + "lieuHackathon VARCHAR(255) NOT NULL,"
                + "urlHackathon VARCHAR(255) NOT NULL"
                + ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

}
