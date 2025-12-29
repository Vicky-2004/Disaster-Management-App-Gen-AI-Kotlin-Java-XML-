package com.example.diastermanagementapp;



public class ForecastModel {
    public String day;
    public String tempMin;
    public String tempMax;
    public String pressure;
    public String windSpeed;
    public String humidity;
    public String iconId;

    public ForecastModel() {
        // Default constructor
    }

    public ForecastModel(String day, String tempMin, String tempMax, String pressure,
                         String windSpeed, String humidity, String iconId) {
        this.day = day;
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.pressure = pressure;
        this.windSpeed = windSpeed;
        this.humidity = humidity;
        this.iconId = iconId;
    }
}

