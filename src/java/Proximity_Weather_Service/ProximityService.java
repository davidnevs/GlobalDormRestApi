package Proximity_Weather_Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ProximityService {
    private static final String OSRM_BASE_URL = "http://router.project-osrm.org/route/v1/driving/";

    public static String getProximity(String userPostcode, String roomPostcode) {
        try {
            // Convert postcodes to lat/long
            double[] userLatLong = GeocodingService.getLatLongFromPostcode(userPostcode);
            double[] roomLatLong = GeocodingService.getLatLongFromPostcode(roomPostcode);

            if (userLatLong == null || roomLatLong == null) {
                return "{\"error\": \"Unable to fetch lat/long for postcodes\"}";
            }

            // Construct the OSRM API URL
            String urlStr = OSRM_BASE_URL + userLatLong[1] + "," + userLatLong[0] + ";" + roomLatLong[1] + "," + roomLatLong[0] + "?overview=false";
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
                return response.toString(); // Return the raw JSON response
            } else {
                System.out.println("Error: Unable to connect to OSRM API. HTTP Code: " + connection.getResponseCode());
                return "{\"error\": \"Unable to fetch proximity data\"}";
            }
        } catch (IOException e) {
            e.printStackTrace();
            return "{\"error\": \"An error occurred while fetching proximity data\"}";
        }
    }
}
