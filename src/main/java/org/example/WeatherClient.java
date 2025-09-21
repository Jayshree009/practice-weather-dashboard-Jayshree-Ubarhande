package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class WeatherClient {
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String apiKey;

    public WeatherClient(String apiKey) {
        this.apiKey = apiKey;
    }

    public Optional<Weather> getCurrentWeather(String city, String units) {
        try {
            String q = URLEncoder.encode(city, StandardCharsets.UTF_8);
            String url = String.format("%s?q=%s&units=%s&appid=%s", BASE_URL, q, units, apiKey);

            HttpRequest req = HttpRequest.newBuilder(URI.create(url)).GET().build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

            if (resp.statusCode() != 200) {
                // Common causes: city not found (404), bad API key (401)
                return Optional.empty();
            }

            JsonNode root = mapper.readTree(resp.body());
            String cityName = root.path("name").asText(city);
            String country  = root.path("sys").path("country").asText("");
            double temp     = root.path("main").path("temp").asDouble(Double.NaN);
            int humidity    = root.path("main").path("humidity").asInt(-1);
            String desc     = root.path("weather").isArray() && root.path("weather").size() > 0
                    ? root.path("weather").get(0).path("description").asText("")
                    : "";

            return Optional.of(new Weather(cityName, country, temp, desc, humidity, units));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
