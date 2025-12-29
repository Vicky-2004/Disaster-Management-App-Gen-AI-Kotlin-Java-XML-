package com.example.diastermanagementapp;


import com.google.android.gms.maps.model.LatLng;

public class Place {
    public String name;
    public String address;
    public LatLng latLng;

    public Place(String name, String address, LatLng latLng) {
        this.name = name;
        this.address = address;
        this.latLng = latLng;
    }
}

