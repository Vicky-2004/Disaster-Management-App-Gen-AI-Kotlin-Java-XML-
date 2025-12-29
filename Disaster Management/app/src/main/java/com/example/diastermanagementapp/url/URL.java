package com.example.diastermanagementapp.url;

import com.example.diastermanagementapp.location.LocationCord;

public class URL {
    private String currentWeatherUrl;
    private String forecastUrl;
    private static String city_url;

    public URL() {
        currentWeatherUrl = "https://api.openweathermap.org/data/2.5/weather?lat="
                + LocationCord.lat + "&lon=" + LocationCord.lon
                + "&appid=" + LocationCord.API_KEY
                + "&units=metric";

        forecastUrl = "https://api.openweathermap.org/data/2.5/forecast?lat="
                + LocationCord.lat + "&lon=" + LocationCord.lon
                + "&appid=" + LocationCord.API_KEY
                + "&units=metric";
    }

    public String getCurrentWeatherUrl() {
        return currentWeatherUrl;
    }

    public String getForecastUrl() {
        return forecastUrl;
    }

    public static void setCity_url(String cityName) {
        city_url = "https://api.openweathermap.org/data/2.5/weather?q="
                + cityName + "&appid=" + LocationCord.API_KEY
                + "&units=metric";
    }

    public static String getCity_url() {
        return city_url;
    }
}

