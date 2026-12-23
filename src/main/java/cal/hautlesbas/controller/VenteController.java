package cal.hautlesbas.controller;

import cal.hautlesbas.dto.VenteRequete;
import cal.hautlesbas.objects.Vente;
import cal.hautlesbas.services.VenteService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.NoSuchElementException;

public class VenteController implements HttpHandler {

    private final VenteService venteService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public VenteController(VenteService venteService) {
        this.venteService = venteService;
    }

    @Override
    public void handle(HttpExchange echange) throws IOException {
        String typeRequete = echange.getRequestMethod();
        System.out.println("Requete de type : " + typeRequete);

        try {
            switch (typeRequete) {
                case "GET":
                    listeVentes(echange);
                    break;

                case "POST":
                    ajouterVente(echange);
                    break;

                case "PATCH":
                    ajouterChaussettes(echange);
                    break;

                case "DELETE":
                    annulerVente(echange);
                    break;

                default:

                    envoyerReponse(echange, 405, "Méthode non autorisée");

            }

        } catch (JacksonException e) {

            envoyerReponse(echange, 400, "Le JSON ou une de ses valeurs est invalide");

        } catch (IllegalArgumentException e) {

            envoyerReponse(echange, 400, e.getMessage());

        } catch (NoSuchElementException e) {

            envoyerReponse(echange, 404, e.getMessage());

        } catch (IllegalStateException e) {

            envoyerReponse(echange, 409, e.getMessage()); // chaussette déjà vendue ici dc...

        } catch (Exception e) {

            e.printStackTrace();
            envoyerReponse(echange, 500, "Erreur interne du serveur");
        }
    }

    // GET /ventes
    private void listeVentes(HttpExchange echange) throws IOException, SQLException {
        envoyerReponse(echange, 200, venteService.lister());
    }

    // POST /ventes
    private void ajouterVente(HttpExchange echange) throws IOException, SQLException {
        VenteRequete requete = checkRequete(echange);
        Vente vente = venteService.creer(requete.getClient(), requete.getChaussetteIds());

        envoyerReponse(echange, 201, vente);
    }

    // PATCH /ventes/1

    private void ajouterChaussettes(HttpExchange echange) throws IOException, SQLException {
        int id = checkId(echange);

        VenteRequete requete = checkRequete(echange);

        Vente vente = venteService.ajouterChaussettes(id, requete.getChaussetteIds());


        envoyerReponse(echange, 200, vente);
    }

     // DELETE /ventes/1
    private void annulerVente(HttpExchange echange) throws IOException, SQLException {
        venteService.annuler(checkId(echange));

        echange.sendResponseHeaders(200, -1); // -1 = corps vide
        echange.close();
    }

    // désirialise ici
    private VenteRequete checkRequete(HttpExchange echange) throws IOException {
        InputStream fluxEntree = echange.getRequestBody();

        String corpsRecu = new String(fluxEntree.readAllBytes(), StandardCharsets.UTF_8);

        fluxEntree.close();

        return objectMapper.readValue(corpsRecu, VenteRequete.class);
    }

    // Sérisalise ici
    private void envoyerReponse(HttpExchange echange, int code, Object objet) throws IOException {
        byte[] octetsReponse = objectMapper.writeValueAsBytes(objet);




        echange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        echange.sendResponseHeaders(code, octetsReponse.length);


        OutputStream fluxSortie = echange.getResponseBody();
        fluxSortie.write(octetsReponse);
        fluxSortie.close();

    }

    // /ventes/1 -> 1
    private int checkId(HttpExchange echange) {

        String id = echange.getRequestURI().getPath().replace("/ventes/", "");

        try {
            return Integer.parseInt(id);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("L'id dans l'URL est manquant ou invalide");
        }
    }
}