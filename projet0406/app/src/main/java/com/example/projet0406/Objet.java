package com.example.projet0406;

import android.util.Log;

public class Objet {
    private int id;
    private String nom_objet;
    private String description_objet;
    private String imageBase64; // ajout du champ pour stocker l'image en Base64

    public Objet(int id, String nom_objet, String description_objet, String imageBase64) {
        this.id = id;
        this.nom_objet = nom_objet;
        this.description_objet = description_objet;
        this.imageBase64 = imageBase64;

        Log.d("Objet", "Création Objet - ID: " + id + ", Nom: " + nom_objet + ", ImageBase64: " + imageBase64);
    }

    public int getId() { return id; }
    public String getNomObjet() { return nom_objet; }
    public String getImageBase64() { return imageBase64; } // getter pour l'image en Base64
    public String getDescriptionObjet() {return description_objet;}
}
