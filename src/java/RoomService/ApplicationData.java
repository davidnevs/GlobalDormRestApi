package RoomService;

import java.io.FileWriter;
import java.util.List;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class ApplicationData {
    private static final String APPLICATIONS_FILE = "data/applications.json";

    // Save a single application to the list
    public static void saveApplication(RoomApplication application) {
        List<RoomApplication> applications = getApplications();
        applications.add(application);
        saveApplications(applications); // Save the entire list after adding
    }

    // Save the entire list of applications
    public static void saveApplications(List<RoomApplication> applications) {
        try (FileWriter writer = new FileWriter(APPLICATIONS_FILE)) {
            Gson gson = new Gson();
            gson.toJson(applications, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Retrieve the list of applications
    public static List<RoomApplication> getApplications() {
        try (FileReader reader = new FileReader(APPLICATIONS_FILE)) {
            Gson gson = new Gson();
            Type listType = new TypeToken<List<RoomApplication>>() {}.getType();
            return gson.fromJson(reader, listType);
        } catch (IOException e) {
            return new ArrayList<>(); // Return an empty list if the file is not found
        }
    }
}
