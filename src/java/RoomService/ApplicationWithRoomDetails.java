package RoomService;

public class ApplicationWithRoomDetails {
    private RoomApplication application;
    private Room room;

    public ApplicationWithRoomDetails(RoomApplication application, Room room) {
        this.application = application;
        this.room = room;
    }

    public RoomApplication getApplication() {
        return application;
    }

    public void setApplication(RoomApplication application) {
        this.application = application;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }
}
