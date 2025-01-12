
package Proximity_Weather_Service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class WeatherService {
    private static final String WEATHER_API_URL = "https://www.7timer.info/bin/api.pl";
    private static final Gson gson = new Gson();

    public String getSimplifiedWeather(String lon, String lat) {
        try {
            String urlStr = WEATHER_API_URL + "?lon=" + lon + "&lat=" + lat + "&product=civil&output=json";
            URL url = new URL(urlStr);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            if (connection.getResponseCode() == 200) {
                StringBuilder response;
                try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                    response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                }

                // Parse the response and return only the first timepoint
                return parseWeatherData(response.toString());
            } else {
                System.out.println("Weather API returned HTTP " + connection.getResponseCode());
                return "{\"error\": \"Weather API failed with HTTP code: " + connection.getResponseCode() + "\"}";
            }
        } catch (IOException e) {
            e.printStackTrace();
            return "{\"error\": \"An error occurred while contacting the Weather API\"}";
        }
    }
    
    private String parseWeatherData(String jsonResponse) {
        try {
            JsonObject jsonObject = gson.fromJson(jsonResponse, JsonObject.class);
            JsonArray dataseries = jsonObject.getAsJsonArray("dataseries");

            // Extract the first timepoint data
            if (dataseries != null && dataseries.size() > 0) {
                JsonObject firstData = dataseries.get(0).getAsJsonObject();
                JsonObject simplified = new JsonObject();
                simplified.addProperty("timepoint", firstData.get("timepoint").getAsInt());
                simplified.addProperty("temperature", firstData.get("temp2m").getAsInt());
                simplified.addProperty("cloudcover", firstData.get("cloudcover").getAsInt());

                JsonObject result = new JsonObject();
                result.add("weather", simplified);
                return gson.toJson(result);
            } else {
                return "{\"error\": \"No weather data available\"}";
            }
        } catch (JsonSyntaxException e) {
            e.printStackTrace();
            return "{\"error\": \"An error occurred while parsing weather data\"}";
        }
    }
}