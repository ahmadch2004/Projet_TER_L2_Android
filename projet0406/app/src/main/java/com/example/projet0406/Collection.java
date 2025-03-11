package com.example.projet0406;

import java.util.List;

public class Collection {
    private int id;
    private String nom_collection;
    private List<Objet> objets;

    public Collection(int id, String nom_collection, List<Objet> objets) {
        this.id = id;
        this.nom_collection = nom_collection;
        this.objets = objets;
    }

    public int getId() { return id; }
    public String getNomCollection() { return nom_collection; }
    public List<Objet> getObjets() { return objets; }
}