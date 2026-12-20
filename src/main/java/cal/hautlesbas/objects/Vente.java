package cal.hautlesbas.objects;

import java.time.LocalDate;
import java.util.List;

public class Vente {
    private int id;
    private LocalDate date;
    private String client;
    private List<Chaussette> chaussettes;
    private double total;

    public Vente(int id, LocalDate date, String client, List<Chaussette> chaussettes, double total) {
        this.id = id;
        this.date = date;
        this.client = client;
        this.chaussettes = chaussettes;
        this.total += chaussettes.size() * chaussettes.getFirst().getPrix();
    }
}
