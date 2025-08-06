package com.ZaiCode.model;

public class WeatherResponse {
    private double temperatureDegrees;
    private double windSpeed;

    public WeatherResponse() {}

    public WeatherResponse(double temperatureDegrees, double windSpeed) {
        this.temperatureDegrees = temperatureDegrees;
        this.windSpeed = windSpeed;
    }

    public double getTemperatureDegrees() {
        return temperatureDegrees;
    }

    public void setTemperatureDegrees(double temperatureDegrees) {
        this.temperatureDegrees = temperatureDegrees;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }

}