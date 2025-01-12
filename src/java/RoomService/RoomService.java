package RoomService;

import Proximity_Weather_Service.GeocodingService;
import Proximity_Weather_Service.ProximityService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;
import java.util.stream.Collectors;
import Proximity_Weather_Service.WeatherService;

@Path("rooms")
public class RoomService {
    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(java.time.LocalDate.class, new LocalDateAdapter())
            .setPrettyPrinting()
            .create();

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public String getAllRooms() {
        List<Room> rooms = RoomData.getRooms();
        System.out.println("Returning rooms: " + rooms);
        return gson.toJson(rooms); // Serializes List<Room> into JSON
    }

    @POST
    @Path("/apply")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String applyForRoom(String applicationJson) {
        RoomApplication application = gson.fromJson(applicationJson, RoomApplication.class);

        // Validate roomId exists
        boolean roomExists = RoomData.getRooms().stream()
            .anyMatch(room -> room.getID() == application.getRoomId());
        if (!roomExists) {
            return "{\"error\": \"Invalid roomId. Room does not exist.\"}";
        }

        // Validate applicationId is unique
        boolean applicationExists = ApplicationData.getApplications().stream()
            .anyMatch(app -> app.getApplicationId() == application.getApplicationId());
        if (applicationExists) {
            return "{\"error\": \"ApplicationId already exists.\"}";
        }

        // Prevent duplicate applications for the same roomId and userId
        boolean duplicateApplication = ApplicationData.getApplications().stream()
            .anyMatch(app -> app.getRoomId() == application.getRoomId() &&
                             app.getUserId().equalsIgnoreCase(application.getUserId()));
        if (duplicateApplication) {
            return "{\"error\": \"Duplicate application. User has already applied for this room.\"}";
        }

        // Validate userId is non-empty
        if (application.getUserId() == null || application.getUserId().trim().isEmpty()) {
            return "{\"error\": \"Invalid userId. Cannot be empty.\"}";
        }

        // Save the application
        application.setStatus("Pending");
        ApplicationData.saveApplication(application);
        return gson.toJson(application);
    }

    @DELETE
    @Path("/cancel/{applicationId}")
    @Produces(MediaType.APPLICATION_JSON)
    public String cancelApplication(@PathParam("applicationId") long applicationId) {
        List<RoomApplication> applications = ApplicationData.getApplications();

        // Find application to cancel
        RoomApplication application = applications.stream()
            .filter(app -> app.getApplicationId() == applicationId)
            .findFirst()
            .orElse(null);

        if (application == null) {
            return "{\"error\": \"ApplicationId does not exist.\"}";
        }

        // Update status
        application.setStatus("Cancelled");
        ApplicationData.saveApplications(applications);

        return gson.toJson(application);
    }

    @GET
    @Path("/history/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    public String getApplicationHistory(@PathParam("userId") String userId) {
        List<RoomApplication> applications = ApplicationData.getApplications();

        // Validate userId exists in the applications
        boolean userExists = applications.stream()
            .anyMatch(app -> app.getUserId().equalsIgnoreCase(userId));
        if (!userExists) {
            return "{\"error\": \"No applications found for the given userId.\"}";
        }

        // Fetch applications for the user with simplified details
        List<ApplicationHistory> userApplications = applications.stream()
            .filter(app -> app.getUserId().equalsIgnoreCase(userId))
            .map(app -> new ApplicationHistory(
                app.getApplicationId(),
                app.getRoomId(),
                app.getUserId(),
                app.getStatus()
            ))
            .collect(Collectors.toList());

        return gson.toJson(userApplications);
    }
    
    @PUT
    @Path("/accept/{applicationId}")
    @Produces(MediaType.APPLICATION_JSON)
    public String acceptApplication(@PathParam("applicationId") long applicationId) {
        List<RoomApplication> applications = ApplicationData.getApplications();

        // Find the application
        RoomApplication application = applications.stream()
            .filter(app -> app.getApplicationId() == applicationId)
            .findFirst()
            .orElse(null);

        if (application == null) {
            return "{\"error\": \"ApplicationId does not exist.\"}";
        }

        // Update the status to "Accepted"
        application.setStatus("Accepted");
        ApplicationData.saveApplications(applications);

        return gson.toJson(application);
    }
    
    @GET
    @Path("/applications/pending")
    @Produces(MediaType.APPLICATION_JSON)
    public String getPendingApplications() {
        List<RoomApplication> applications = ApplicationData.getApplications();

        // Filter applications with status "Pending"
        List<RoomApplication> pendingApplications = applications.stream()
            .filter(app -> "Pending".equalsIgnoreCase(app.getStatus()))
            .collect(Collectors.toList());

        if (pendingApplications.isEmpty()) {
            return "{\"error\": \"No pending applications found.\"}";
        }

        return gson.toJson(pendingApplications);
    }
    
    @GET
    @Path("/proximity")
    @Produces(MediaType.APPLICATION_JSON)
    public String getProximity(
        @QueryParam("userPostcode") String userPostcode,
        @QueryParam("roomId") long roomId
    ) {
        // Fetch room details using roomId
        Room room = RoomData.getRooms().stream()
            .filter(r -> r.getID() == roomId)
            .findFirst()
            .orElse(null);

        if (room == null) {
            return "{\"error\": \"Room not found\"}";
        }

        // Get room's postcode
        String roomPostcode = room.getLocation().getPostcode();

        // Call ProximityService to get distance and duration
        return ProximityService.getProximity(userPostcode, roomPostcode);
    }
    
    @GET
    @Path("/weather/room")
    @Produces(MediaType.APPLICATION_JSON)
    public String getRoomWeather(@QueryParam("roomId") long roomId) {
        Room room = RoomData.getRooms().stream()
            .filter(r -> r.getID() == roomId)
            .findFirst()
            .orElse(null);

        if (room == null) {
            return "{\"error\": \"Room not found\"}";
        }

        String postcode = room.getLocation().getPostcode();
        double[] latLon = GeocodingService.getLatLongFromPostcode(postcode);
        if (latLon == null) {
            return "{\"error\": \"Unable to resolve postcode to lat/lon\"}";
        }

        WeatherService weatherService = new WeatherService();
        return weatherService.getSimplifiedWeather(
            String.valueOf(latLon[1]),
            String.valueOf(latLon[0])
        );
    }
    
    @GET
    @Path("/weather/postcode")
    @Produces(MediaType.APPLICATION_JSON)
    public String getWeatherByPostcode(@QueryParam("postcode") String postcode) {
        double[] latLon = GeocodingService.getLatLongFromPostcode(postcode);
        if (latLon == null) {
            return "{\"error\": \"Unable to resolve postcode to lat/lon\"}";
        }

        WeatherService weatherService = new WeatherService();
        return weatherService.getSimplifiedWeather(
            String.valueOf(latLon[1]),
            String.valueOf(latLon[0]));
    }
}