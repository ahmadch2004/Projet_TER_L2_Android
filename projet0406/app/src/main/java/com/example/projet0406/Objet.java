package com.example.projet0406;

public class Objet {
    private int id;
    private String nom_objet;
    private String image_url;

    public Objet(int id, String nom_objet, String image_url) {
        this.id = id;
        this.nom_objet = nom_objet;
        this.image_url = image_url;
    }

    public int getId() { return id; }
    public String getNomObjet() { return nom_objet; }
    public String getImageUrl() { return image_url; }
}