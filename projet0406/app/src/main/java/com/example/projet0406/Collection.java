package com.example.projet0406;

import java.util.ArrayList;
import java.util.List;

public class Collection {
    private int id;
    private String nom_collection;
    private List<Objet> objets;

    public Collection(int id, String nom_collection, List<Objet> objets) {
        this.id = id;
        this.nom_collection = nom_collection;
        this.objets = objets != null ? objets : new ArrayList<>();
    }

    public int getId() { return id; }
    public String getNomCollection() { return nom_collection; }
    public List<Objet> getObjets() { return objets; }
    
    public void addObjet(Objet objet) {
        if (objets == null) {
            objets = new ArrayList<>();
        }
        objets.add(objet);
    } //garder car version precedente marchait avec, mais normalement inutile
}