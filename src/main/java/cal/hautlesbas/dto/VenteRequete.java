package cal.hautlesbas.dto;

import cal.hautlesbas.objects.Chaussette;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// Le JSON reçu pour ajouter ou edit une ventes.
public class VenteRequete {

    private String client;
    private List<Chaussette> chaussettes = List.of();

    // pour jackson
    public VenteRequete() {
    }


    public String getClient() {

        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public void setChaussettes(List<Chaussette> chaussettes) {
        this.chaussettes = (chaussettes != null) ? chaussettes : List.of();
    }

    // on garde seulement les ids, le Set enlève les doublons
    public Set<Integer> getChaussetteIds() {

        return chaussettes.stream()

                .map(chaussette -> chaussette.getId())
                .collect(Collectors.toSet());

    }
}