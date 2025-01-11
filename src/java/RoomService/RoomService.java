package RoomService;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;
import java.util.stream.Collectors;

@Path("rooms")
public class RoomService {
    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(java.time.LocalDate.class, new LocalDateAdapter())
            .create();

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public String getAllRooms() {
        List<Room> rooms = RoomData.getRooms();
        System.out.println("Returning rooms: " + rooms);
        return gson.toJson(rooms);
    }

    @POST
    @Path("/apply")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String applyForRoom(String applicationJson) {
        // Deserialize JSON into a RoomApplication object
        RoomApplication application = gson.fromJson(applicationJson, RoomApplication.class);

        // Simulate saving the application
        application.setStatus("Pending");
        ApplicationData.saveApplication(application); // Save the application

        return gson.toJson(application); // Return the saved application
    }

    @DELETE
    @Path("/cancel/{applicationId}")
    @Produces(MediaType.APPLICATION_JSON)
    public String cancelApplication(@PathParam("applicationId") long applicationId) {
        // Fetch all applications
        List<RoomApplication> applications = ApplicationData.getApplications();

        // Find the application to cancel
        for (RoomApplication app : applications) {
            if (app.getApplicationId() == applicationId) {
                // Update the status to "Cancelled"
                app.setStatus("Cancelled");

                // Save the updated applications list
                ApplicationData.saveApplications(applications);

                // Return the updated application as JSON
                return gson.toJson(app);
            }
        }

        // If not found, return an error response
        return "{\"error\": \"Application not found\"}";
    }

    @GET
    @Path("/history/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    public String getApplicationHistory(@PathParam("userId") String userId) {
        List<RoomApplication> applications = ApplicationData.getApplications();

        // Filter applications by userId
        List<RoomApplication> userApplications = applications.stream()
                .filter(app -> app.getUserId().equalsIgnoreCase(userId))
                .collect(Collectors.toList());
        return gson.toJson(userApplications);
    }
}