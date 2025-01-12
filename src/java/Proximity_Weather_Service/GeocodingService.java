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
import java.net.URLEncoder;

public class GeocodingService {
    private static final String API_KEY = "d1b32385d9864947ac444a10895d86af";
    private static final String GEOCODING_BASE_URL = "https://api.opencagedata.com/geocode/v1/json";
    private static final Gson gson = new Gson();

    public static double[] getLatLongFromPostcode(String postcode) {
        try {
            // Construct the API URL
            String urlStr = GEOCODING_BASE_URL + "?q=" + URLEncoder.encode(postcode, "UTF-8") + "&key=" + API_KEY;
            URL url = new URL(urlStr);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            // Check response code
            if (connection.getResponseCode() == 200) {
                StringBuilder response;
                try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                    response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                }

                // Parse the JSON response using Gson
                return parseLatLongFromResponse(response.toString());
            } else {
                System.out.println("Error: Unable to connect to Geocoding API. HTTP Code: " + connection.getResponseCode());
                return null;
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static double[] parseLatLongFromResponse(String jsonResponse) {
        try {
            JsonObject jsonObject = gson.fromJson(jsonResponse, JsonObject.class);
            JsonArray results = jsonObject.getAsJsonArray("results");
            if (results != null && results.size() > 0) {
                JsonObject geometry = results.get(0).getAsJsonObject().getAsJsonObject("geometry");
                double lat = geometry.get("lat").getAsDouble();
                double lon = geometry.get("lng").getAsDouble();
                return new double[]{lat, lon};
            }
        } catch (JsonSyntaxException e) {
            e.printStackTrace();
        }
        return null;
    }
}
