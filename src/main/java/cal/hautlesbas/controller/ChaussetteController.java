package cal.hautlesbas.controller;

import cal.hautlesbas.objects.Chaussette;
import cal.hautlesbas.services.ChaussetteService;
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

public class ChaussetteController implements HttpHandler {

    private final ChaussetteService chaussetteService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ChaussetteController(ChaussetteService chaussetteService) {
        this.chaussetteService = chaussetteService;
    }

    @Override
    public void handle(HttpExchange echange) throws IOException {
        String typeRequete = echange.getRequestMethod();
        System.out.println("Requete de type : " + typeRequete);

        try {
            switch (typeRequete) {
                case "GET":
                    listeChaussettes(echange);
                    break;

                case "POST":
                    ajouterChaussette(echange);
                    break;

                case "PUT":
                    modifierChaussette(echange);
                    break;

                case "DELETE":
                    supprimerChaussette(echange);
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
        } catch (Exception e) {

                 e.printStackTrace();
                        envoyerReponse(echange, 500, "Erreur interne du serveur");
        }
    }

    // GET /chaussettes ou GET /chaussettes avec les params genre
    // /chaussettes?couleur=rose&taille=medium
    private void listeChaussettes(HttpExchange echange) throws IOException, SQLException {

        String couleur = null;
        String taille = null;
        String query = echange.getRequestURI().getQuery();

        if (query != null) {
            for (String parametre : query.split("&")) {

                if (parametre.startsWith("couleur=")) {

                    couleur = parametre.replace("couleur=", "");

                }

                if (parametre.startsWith("taille=")) {

                    taille = parametre.replace("taille=", "");
                }
            }
        }

        envoyerReponse(echange, 200, chaussetteService.rechercher(couleur, taille));
    }

    // POST /chaussettes
    private void ajouterChaussette(HttpExchange echange) throws IOException, SQLException {

        Chaussette chaussette = lireChaussette(echange);


        envoyerReponse(echange, 201, chaussetteService.ajouter(chaussette));
    }

    // PUT /chaussettes/1

    private void modifierChaussette(HttpExchange echange) throws IOException, SQLException {
        int id = lireId(echange);

        Chaussette chaussette = lireChaussette(echange);


        envoyerReponse(echange, 200, chaussetteService.modifier(id, chaussette));
    }

    // DELETE /chaussettes/1
    private void supprimerChaussette(HttpExchange echange) throws IOException, SQLException {


        chaussetteService.supprimer(lireId(echange));


        echange.sendResponseHeaders(200, -1); // -1 = corps vide
        echange.close();

    }

    // Désérialisation : JSON -> Chaussette
    private Chaussette lireChaussette(HttpExchange echange) throws IOException {

        InputStream fluxEntree = echange.getRequestBody();

        String corpsRecu = new String(fluxEntree.readAllBytes(), StandardCharsets.UTF_8);
        fluxEntree.close();


        return objectMapper.readValue(corpsRecu, Chaussette.class);
    }

    // Sérialisation : objet -> JSON
    private void envoyerReponse(HttpExchange echange, int code, Object objet) throws IOException {


        byte[] octetsReponse = objectMapper.writeValueAsBytes(objet);

        echange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");

        echange.sendResponseHeaders(code, octetsReponse.length);


        OutputStream fluxSortie = echange.getResponseBody();
        fluxSortie.write(octetsReponse);
        fluxSortie.close();


    }

    // /chaussettes/1 -> 1
    private int lireId(HttpExchange echange) {


        String id = echange.getRequestURI().getPath().replace("/chaussettes/", "");

        try {

            return Integer.parseInt(id);

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException("L'id dans l'URL est manquant ou invalide");


        }
    }
}