
package orchestrator.weather;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class WeatherService {
    private static final String WEATHER_API_URL = "https://api.7timer.info/bin/api.pl";
    private static final Gson gson = new Gson();

    /**
     * Fetches weather data for a given latitude, longitude, language, and unit.
     *
     * @param lon     Longitude of the location
     * @param lat     Latitude of the location
     * @param lang    Language for the response
     * @param unit    Unit system (metric/imperial)
     * @return JSON string containing weather data
     */
    public String getJSON(String lon, String lat, String lang, String unit) {
        try {
            // Construct the weather API URL
            String urlStr = WEATHER_API_URL + "?lon=" + lon + "&lat=" + lat + "&product=civil&output=json";
            URL url = new URL(urlStr);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            // Handle the response
            if (connection.getResponseCode() == 200) {
                StringBuilder response;
                try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                    response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                }

                // Optionally parse or process the JSON here
                return response.toString();
            } else {
                System.out.println("Error: Unable to connect to weather API. HTTP Code: " + connection.getResponseCode());
                return "{\"error\": \"Unable to fetch weather data\"}";
            }
        } catch (IOException e) {
            e.printStackTrace();
            return "{\"error\": \"An error occurred while fetching weather data\"}";
        }
    }

    /**
     * Extracts and formats the weather data from the API response.
     *
     * @param jsonResponse The raw JSON response from the API
     * @return Simplified weather information as a string
     */
    public String formatWeatherData(String jsonResponse) {
        try {
            // Parse the JSON response
            JsonObject jsonObject = gson.fromJson(jsonResponse, JsonObject.class);
            if (jsonObject.has("datasery")) {
                return jsonObject.get("datasery").toString(); // Return the raw "datasery" array
            } else {
                return "{\"error\": \"Invalid weather data format\"}";
            }
        } catch (JsonSyntaxException e) {
            e.printStackTrace();
            return "{\"error\": \"An error occurred while parsing weather data\"}";
        }
    }
}