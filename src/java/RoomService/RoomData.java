package RoomService;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

public class RoomData {
    private static final List<Room> rooms;

    static {
        List<Room> tempRooms;
        try {
            File file = new File("rooms.json");
            System.out.println("Absolute file path: " + file.getAbsolutePath());
            System.out.println("File exists: " + file.exists());

            if (file.exists()) {
                FileReader reader = new FileReader(file);

                // Register LocalDate adapter
                Gson gson = new GsonBuilder()
                        .registerTypeAdapter(java.time.LocalDate.class, new LocalDateAdapter())
                        .setPrettyPrinting()
                        .create();

                RoomWrapper roomWrapper = gson.fromJson(reader, RoomWrapper.class); // Deserializes JSON into List<Room>
                tempRooms = roomWrapper.getRooms(); // Deserializes JSON into List<Room>
                System.out.println("Rooms loaded successfully: " + tempRooms);
            } else {
                System.out.println("rooms.json file not found.");
                tempRooms = List.of(); // Empty list if file is missing
            }
        } catch (IOException e) {
            e.printStackTrace();
            tempRooms = List.of(); // Empty list on error
        }
        rooms = tempRooms;
    }

    public static List<Room> getRooms() {
        return rooms;
    }
}

