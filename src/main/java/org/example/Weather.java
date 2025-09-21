package org.example;

public class Weather {
    private final String city;
    private final String country;
    private final double temp;
    private final String description;
    private final int humidity;
    private final String units; // "metric" or "imperial"

    public Weather(String city, String country, double temp, String description, int humidity, String units) {
        this.city = city;
        this.country = country;
        this.temp = temp;
        this.description = description;
        this.humidity = humidity;
        this.units = units;
    }

    public String city() { return city; }
    public String country() { return country; }
    public double temp() { return temp; }
    public String description() { return description; }
    public int humidity() { return humidity; }
    public String units() { return units; }

    public String tempWithUnit() {
        String unitSymbol = "metric".equals(units) ? "°C" : "°F";
        return String.format("%.1f %s", temp, unitSymbol);
    }
}
