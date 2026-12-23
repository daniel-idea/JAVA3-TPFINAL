package cal.hautlesbas.services;

import cal.hautlesbas.objects.Chaussette;
import cal.hautlesbas.repository.ChaussetteRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class ChaussetteService {


    private final ChaussetteRepository chaussetteRepository;


    public ChaussetteService(ChaussetteRepository chaussetteRepository) {


        this.chaussetteRepository = chaussetteRepository;
    }


    public Chaussette ajouter(Chaussette chaussette) throws SQLException {


        verifierChamps(chaussette);


        return chaussetteRepository.ajouter(chaussette);
    }

    public Chaussette modifier(int id, Chaussette chaussette) throws SQLException {

        verifierChamps(chaussette);


        chaussette.setId(id); // l'id vient de l'URL, on ne peut pas le changer


        if (!chaussetteRepository.modifier(chaussette)) {

            throw new NoSuchElementException("La chaussette id " + id + " n'existe pas sauf si déjà vendu.");


        }
        return chaussette;
    }

    public void supprimer(int id) throws SQLException {

       if (!chaussetteRepository.supprimer(id)) {

           throw new NoSuchElementException("La chaussette id " + id + " n'existe pas sauf si déjà vendu.");


       }
    }

    public List<Chaussette> rechercher(String couleur, String taille) throws SQLException {


        List<Chaussette> resultats = new ArrayList<>();



        for (Chaussette chaussette : chaussetteRepository.listerDisponibles()) {

            boolean bonneCouleur = couleur == null || chaussette.getCouleur().equalsIgnoreCase(couleur);

            boolean bonneTaille = taille == null || chaussette.getTaille().equalsIgnoreCase(taille);


            if (bonneCouleur && bonneTaille) {

                resultats.add(chaussette);
            }


        }

        return resultats;
    }

    // les setters valident les valeurs, ici on vérifie qu'il ne manque aucun champ
    private void verifierChamps(Chaussette chaussette) {

        if (chaussette.getTaille() == null || chaussette.getCouleur() == null || chaussette.getTissu() == null || chaussette.getPrix() == 0) {

            throw new IllegalArgumentException("La taille, la couleur, le tissu et le prix sont obligatoires.");


        }
    }
}