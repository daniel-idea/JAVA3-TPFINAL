package cal.hautlesbas.objects;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Vente {
    private int id;
    private LocalDate date;
    private String client;
    private Set<Chaussette> chaussettes;
    private double total;


    // jackson
    public Vente() {
        this.chaussettes = new HashSet<>();
    }

    public Vente(int id, LocalDate date, String client, Set<Chaussette> chaussettes) {
        this.id = id;
        this.date = date;
        this.client = client;

        setChaussettes(chaussettes);
        calculerTotal();
    }

    public int getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getClient() {
        return client;
    }

    public Set<Chaussette> getChaussettes() {
        return chaussettes;
    }

    public double getTotal() {
        return total;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setClient(String client) {
        if(client == null || client.isBlank()){
            throw new IllegalArgumentException("Le nom client ne peut être vide");
        }
        this.client = client;
    }

    // si chaussett null on refait un hashset..
    public void setChaussettes(Set<Chaussette> chaussettes) {
        this.chaussettes = (chaussettes != null) ? chaussettes : new HashSet<>();
    }

    public void setTotal(double total) {
        this.total = total;
    }

    private void calculerTotal() {
        double somme = 0;
        for (Chaussette c : chaussettes) {
            somme += c.getPrix();
        }
        this.total = Math.round(somme * 100.0) / 100.0;
    }
}
