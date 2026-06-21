package com.example.rezervisipolazak.Utils.Modeli;

import com.google.gson.annotations.SerializedName;

public class Route {
    private int id;

    @SerializedName("mestoPolaska")
    private String mestoPolaska;

    @SerializedName("mestoDolaska")
    private String mestoDolaska;

    @SerializedName("vremePolaska")
    private String vremePolaska;

    @SerializedName("vremeDolaska")
    private String vremeDolaska;

    @SerializedName("cena")
    private double cena;

    @SerializedName("slobodnaMesta")
    private int slobodnaMesta;



    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMestoPolaska() { return mestoPolaska; }
    public void setMestoPolaska(String mestoPolaska) { this.mestoPolaska = mestoPolaska; }

    public String getMestoDolaska() { return mestoDolaska; }
    public void setMestoDolaska(String mestoDolaska) { this.mestoDolaska = mestoDolaska; }

    public String getVremePolaska() { return vremePolaska; }
    public void setVremePolaska(String vremePolaska) { this.vremePolaska = vremePolaska; }

    public String getVremeDolaska() { return vremeDolaska; }
    public void setVremeDolaska(String vremeDolaska) { this.vremeDolaska = vremeDolaska; }

    public double getCena() { return cena; }
    public void setCena(double cena) { this.cena = cena; }

    public int getSlobodnaMesta() { return slobodnaMesta; }
    public void setSlobodnaMesta(int slobodnaMesta) { this.slobodnaMesta = slobodnaMesta; }
}