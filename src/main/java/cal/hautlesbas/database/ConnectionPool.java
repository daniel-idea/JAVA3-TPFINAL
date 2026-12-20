package cal.hautlesbas.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionPool {

    private static HikariDataSource dataSource;


    // On init le pool de connexion call une fois au démarrage.

    public void static initialiser() {
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl("jdbc:h2:./data/hautlesbasDB");
        config.setUsername("sa");
        config.setPassword("");
        config.setDriverClassName("org.h2.Driver");

        config.setMaximumPoolSize(10);        // Maximum 10 connexions
        config.setMinimumIdle(2);             // Minimum 2 connexions en attente
        config.setConnectionTimeout(30000);    // Timeout de 30 secondes
        config.setIdleTimeout(600000);         // Fermer après 10 minutes d'inactivité
        config.setMaxLifetime(1800000);

        config.setPoolName("PoolHautLesBas");

        // Requête de test de connexion
        config.setConnectionTestQuery("SELECT 1");

        // Auto-commit activé par défaut (on le mettra à false manuellement dans les transactions)
        config.setAutoCommit(true);

        dataSource = new HikariDataSource(config);

        System.out.println("✓ Pool de connexion initialisé");
    }


    public static DataSource getDataSource() {
        if(dataSource == null) {
            throw new IllegalStateException("Le pool n'est pas initialisé");
        };
        return dataSource;
    }

    public static void fermer() {
        if(dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("✓ Pool de connexion fermé");
        }
    }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }



}
