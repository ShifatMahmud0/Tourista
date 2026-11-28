package model;

// Add Gson dependency to your client's pom.xml/build.gradle if not already there
// <dependency> <groupId>com.google.code.gson</groupId> <artifactId>gson</artifactId> <version>2.10.1</version> </dependency>

public class TravelPost {
    private int id;
    private int userId;
    private String userName;
    private String caption;
    private String imageUrl; // Path to image on server or URL
    private String timestamp;

    // Constructor for new posts from client to server
    public TravelPost(int userId, String caption, String imageUrl) {
        this.userId = userId;
        this.caption = caption;
        this.imageUrl = imageUrl; // This will be the temporary local path/URI
    }

    // Constructor for received posts from server (includes userName and server-side imageUrl)
    public TravelPost(int id, int userId, String userName, String caption, String imageUrl, String timestamp) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.caption = caption;
        this.imageUrl = imageUrl;
        this.timestamp = timestamp;
    }

    // Getters (needed for Gson to serialize/deserialize)
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getCaption() { return caption; }
    public String getImageUrl() { return imageUrl; }
    public String getTimestamp() { return timestamp; }

    // Setters (if needed, e.g., if ID is assigned after creation)
    public void setId(int id) { this.id = id; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}