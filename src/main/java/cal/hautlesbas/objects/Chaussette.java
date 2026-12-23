package cal.hautlesbas.objects;

import java.util.Locale;
import java.util.Set;

public class Chaussette {

    private int id;
    private String taille;
    private String couleur;
    private String tissu;
    private double prix;


    // les seules tailles autorisées.
    private static final Set<String> TAILLE_CHAUSSETTE_REQUIREMENT = Set.of("petit", "medium", "grand");

    public Chaussette(int id, String taille, String couleur, String tissu, double prix) {
        this.id = id;
        this.taille = taille;
        this.couleur = couleur;
        this.tissu = tissu;
        this.prix = prix;
    }

    // pour jackson
    public Chaussette() {

    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTaille(String taille) {
        if(taille == null || !TAILLE_CHAUSSETTE_REQUIREMENT.contains(taille.toLowerCase())) {
            throw new IllegalArgumentException("La taille doit être UNIQUEMENT : petit, medium ou grand");
        }
        this.taille = taille.toLowerCase();
    }

    public void setCouleur(String couleur) {
        if(couleur == null ||  couleur.isBlank()) {

            throw new IllegalArgumentException("La couleure ne peut être vide");
        }
        this.couleur = couleur;
    }

    public void setTissu(String tissu) {
        if(tissu == null ||  tissu.isBlank() ) {

            throw  new IllegalArgumentException("Le tissu ne peut être vide");
        }

        this.tissu = tissu;

    }

    public void setPrix(double prix) {
        if(prix <= 0) {
            throw new IllegalArgumentException("Le prix doit être positif !");
        }
        this.prix = prix;
    }

    public int getId() {
        return id;
    }

    public String getTaille() {
        return taille;
    }

    public String getCouleur() {
        return couleur;
    }

    public String getTissu() {
        return tissu;
    }

    public double getPrix() {
        return prix;
    }
}
