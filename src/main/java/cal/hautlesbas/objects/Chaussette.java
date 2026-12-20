package cal.hautlesbas.objects;

public class Chaussette {

    private int id;
    private String taille;
    private String couleur;
    private String tissu;
    private double prix;

    public Chaussette(int id, String taille, String couleur, String tissu, double prix) {
        this.id = id;
        this.taille = taille;
        this.couleur = couleur;
        this.tissu = tissu;
        this.prix = prix;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTaille(String taille) {
        this.taille = taille;
    }

    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }

    public void setTissu(String tissu) {
        this.tissu = tissu;
    }

    public void setPrix(double prix) {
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
