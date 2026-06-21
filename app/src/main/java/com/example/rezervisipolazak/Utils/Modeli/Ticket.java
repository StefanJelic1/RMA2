package com.example.rezervisipolazak.Utils.Modeli;

import com.google.gson.annotations.SerializedName;

public class Ticket {
    private int id;
    @SerializedName("user_id")
    private int userId;

    @SerializedName("route_id")
    private int routeId;

    @SerializedName("vreme_kupovine")
    private String vremeKupovine;


    private Route route;

    public Ticket(int userId, int routeId) {
        this.userId = userId;
        this.routeId = routeId;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getRouteId() { return routeId; }
    public String getVremeKupovine() { return vremeKupovine; }
    public Route getRoute() { return route; }
}
