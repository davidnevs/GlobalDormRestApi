package RoomService;

public class ApplicationHistory {
    private long applicationId;
    private long roomId;
    private String userId;
    private String status;

    public ApplicationHistory(long applicationId, long roomId, String userId, String status) {
        this.applicationId = applicationId;
        this.roomId = roomId;
        this.userId = userId;
        this.status = status;
    }

    // Getters and Setters
    public long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(long applicationId) {
        this.applicationId = applicationId;
    }

    public long getRoomId() {
        return roomId;
    }

    public void setRoomId(long roomId) {
        this.roomId = roomId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}