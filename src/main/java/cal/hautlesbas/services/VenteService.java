package cal.hautlesbas.services;

import cal.hautlesbas.objects.Vente;
import cal.hautlesbas.repository.VenteRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

public class VenteService {

    private final VenteRepository venteRepository;

    public VenteService(VenteRepository venteRepository) {


        this.venteRepository = venteRepository;


    }

    public Vente creer(String client, Set<Integer> chaussetteIds) throws SQLException {

        if (client == null || client.isBlank()) {

            throw new IllegalArgumentException("Le nom du client est obligatoire.");


        }


        verifierChaussettes(chaussetteIds);



        return venteRepository.newVente(client, chaussetteIds);


    }

    public Vente ajouterChaussettes(int venteId, Set<Integer> chaussetteIds) throws SQLException {

        verifierChaussettes(chaussetteIds);

        return venteRepository.ajouterChaussettes(venteId, chaussetteIds);
    }

    public void annuler(int id) throws SQLException {

        if (!venteRepository.supprimer(id)) {

            throw new NoSuchElementException("La vente id " + id + " n'existe pas.");
        }


    }

    public List<Vente> lister() throws SQLException {


        return venteRepository.listerToutes();



    }

    private void verifierChaussettes(Set<Integer> chaussetteIds) {
        if (chaussetteIds == null || chaussetteIds.isEmpty()) {

            throw new IllegalArgumentException("Il faut choisir au moins une chaussette.");


        }
    }
}