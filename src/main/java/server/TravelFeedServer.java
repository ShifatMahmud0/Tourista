package server;

import com.google.gson.Gson;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import db.DBConnection;

// Model class for Post
class Post {
    private int id;
    private int userId;
    private String userName;
    private String caption;
    String imageUrl;
    private String timestamp;

    public Post(int userId, String caption, String imageUrl) {
        this.userId = userId;
        this.caption = caption;
        this.imageUrl = imageUrl;
    }

    public Post(int id, int userId, String userName, String caption, String imageUrl, String timestamp) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.caption = caption;
        this.imageUrl = imageUrl;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getCaption() { return caption; }
    public String getImageUrl() { return imageUrl; }
    public String getTimestamp() { return timestamp; }

    public void setId(int id) { this.id = id; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}

public class TravelFeedServer {
    private static final int PORT = 8081;
    private static final String IMAGE_UPLOAD_DIR = "uploaded_images/";

    private static Set<ClientHandler> clientHandlers = Collections.synchronizedSet(new HashSet<>());
    private static Gson gson = new Gson();

    public static void main(String[] args) {
        try {
            Path uploadPath = Paths.get(IMAGE_UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                System.out.println("Created upload directory: " + uploadPath.toAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("Could not create image upload directory: " + e.getMessage());
            return;
        }

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Travel Feed Server started on port " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress().getHostAddress());
                ClientHandler handler = new ClientHandler(clientSocket);
                clientHandlers.add(handler);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    public static void broadcastPost(Post post) {
        String postJson = gson.toJson(post);
        synchronized (clientHandlers) {
            for (ClientHandler handler : clientHandlers) {
                handler.send(postJson);
            }
        }
    }

    private static class ClientHandler implements Runnable {
        private Socket clientSocket;
        private DataInputStream dataIn;
        private DataOutputStream dataOut;

        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
            try {
                dataIn = new DataInputStream(clientSocket.getInputStream());
                dataOut = new DataOutputStream(clientSocket.getOutputStream());
            } catch (IOException e) {
                System.err.println("Error initializing client streams: " + e.getMessage());
                closeResources();
            }
        }

        public void send(String message) {
            try {
                dataOut.writeUTF(message);
                dataOut.flush();
            } catch (IOException e) {
                System.err.println("Error sending to client: " + e.getMessage());
            }
        }

        @Override
        public void run() {
            try {
                while (true) {
                    String command = dataIn.readUTF();
                    System.out.println("Received command: " + command);

                    if (command.startsWith("POST_UPLOAD:")) {
                        handlePostUpload(command.substring("POST_UPLOAD:".length()));
                    } else if (command.equals("REQUEST_ALL_POSTS")) {
                        sendAllPostsToClient();
                    } else if (command.startsWith("REQUEST_IMAGE:")) {
                        String imageName = command.substring("REQUEST_IMAGE:".length());
                        sendImageToClient(imageName);
                    }
                }
            } catch (IOException e) {
                System.out.println("Client disconnected or error: " + e.getMessage());
            } finally {
                closeResources();
            }
        }

        private void handlePostUpload(String postJson) {
            try {
                Post post = gson.fromJson(postJson, Post.class);
                int imageSize = dataIn.readInt();

                if (imageSize > 0) {
                    byte[] imageBytes = new byte[imageSize];
                    dataIn.readFully(imageBytes);

                    String fileName = "post_" + System.currentTimeMillis() + ".jpg";
                    Path imagePath = Paths.get(IMAGE_UPLOAD_DIR, fileName);
                    Files.write(imagePath, imageBytes);
                    post.imageUrl = fileName;
                } else {
                    post.imageUrl = "";
                }

                int postId = savePostToDatabase(post);
                post.setId(postId);
                post.setUserName(getUserNameById(post.getUserId()));
                post.setTimestamp(new Timestamp(System.currentTimeMillis()).toString());

                broadcastPost(post);
            } catch (IOException | SQLException e) {
                System.err.println("Error processing post upload: " + e.getMessage());
            }
        }

        private int savePostToDatabase(Post post) throws SQLException {
            String sql = "INSERT INTO travel_posts (user_id, caption, image_url) VALUES (?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, post.getUserId());
                stmt.setString(2, post.getCaption());
                stmt.setString(3, post.getImageUrl());
                stmt.executeUpdate();

                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) return rs.getInt(1);
            }
            return -1;
        }

        private String getUserNameById(int userId) {
            String sql = "SELECT name FROM users WHERE id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) return rs.getString("name");
            } catch (SQLException e) {
                System.err.println("Error fetching user name: " + e.getMessage());
            }
            return "Unknown";
        }

        private void sendAllPostsToClient() {
            String sql = "SELECT tp.id, tp.user_id, u.name, tp.caption, tp.image_url, tp.timestamp " +
                    "FROM travel_posts tp JOIN users u ON tp.user_id = u.id ORDER BY tp.timestamp ASC";
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    Post post = new Post(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getString("name"),
                            rs.getString("caption"),
                            new File(rs.getString("image_url")).getName(),
                            rs.getTimestamp("timestamp").toString()
                    );
                    send(gson.toJson(post));
                }
            } catch (SQLException e) {
                System.err.println("Error sending all posts: " + e.getMessage());
            }
        }

        private void sendImageToClient(String imageName) {
            Path imagePath = Paths.get(IMAGE_UPLOAD_DIR, imageName);
            try {
                if (Files.exists(imagePath)) {
                    byte[] imageBytes = Files.readAllBytes(imagePath);
                    dataOut.writeInt(imageBytes.length);
                    dataOut.write(imageBytes);
                    dataOut.flush();
                    System.out.println("Image sent: " + imageName);
                } else {
                    dataOut.writeInt(-1);
                    dataOut.flush();
                    System.err.println("Requested image not found: " + imageName);
                }
            } catch (IOException e) {
                System.err.println("Error sending image: " + e.getMessage());
                try {
                    dataOut.writeInt(-2);
                    dataOut.flush();
                } catch (IOException ex) {
                    System.err.println("Failed to report error to client.");
                }
            }
        }

        private void closeResources() {
            try {
                if (dataIn != null) dataIn.close();
                if (dataOut != null) dataOut.close();
                if (clientSocket != null) clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing client: " + e.getMessage());
            } finally {
                clientHandlers.remove(this);
                System.out.println("Client disconnected.");
            }
        }
    }
}
