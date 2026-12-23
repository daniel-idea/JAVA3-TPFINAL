package cal.hautlesbas;

import cal.hautlesbas.controller.ChaussetteController;
import cal.hautlesbas.controller.VenteController;
import cal.hautlesbas.database.ConnectionPool;
import cal.hautlesbas.database.DatabaseInit;
import cal.hautlesbas.repository.ChaussetteRepository;
import cal.hautlesbas.repository.VenteRepository;
import cal.hautlesbas.services.ChaussetteService;
import cal.hautlesbas.services.VenteService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {

    public static void main(String[] args) throws IOException {
        // On init la DB
        ConnectionPool.initialiser();
        DatabaseInit.initialiserBase();

        // Injection des dépendences ici
        ChaussetteRepository chaussetteRepository = new ChaussetteRepository(ConnectionPool.getDataSource());
        VenteRepository venteRepository = new VenteRepository(ConnectionPool.getDataSource());

        ChaussetteService chaussetteService = new ChaussetteService(chaussetteRepository);
        VenteService venteService = new VenteService(venteRepository);

        // serv HTTP ici..
        HttpServer serveur = HttpServer.create(new InetSocketAddress(8000), 0);
        serveur.createContext("/chaussettes", new ChaussetteController(chaussetteService));
        serveur.createContext("/ventes", new VenteController(venteService));

        // et on démarre.
        serveur.setExecutor(null);
        serveur.start();

        System.out.println("Serveur démarré et en écoute sur le port 8000");
    }
}