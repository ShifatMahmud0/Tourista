# Tourista 🌍

**A JavaFX-based travel community desktop application.**

Tourista is a desktop application concept that brings travelers together through personal profiles, private and group messaging, and a community travel feed where users can share captions and photos.

> Academic / portfolio project. The repository documents the current implementation; it is not presented as a production-ready service.

## Features

- **Account registration and login** — create an account with a name, email address, password, and travel interests.
- **User profiles** — view account information, interests, and user role.
- **Private messaging** — send messages between users.
- **Group chat** — participate in a shared group conversation.
- **Travel community feed** — publish travel captions and images and view posts from other users.
- **Image transfer** — transfer post images between the JavaFX client and the feed server over a TCP socket.
- **Admin panel** — view and manage registered users and travel posts.

## Technology stack

| Technology | Purpose |
|---|---|
| Java 17 | Application language and runtime target |
| JavaFX / FXML | Desktop UI and screen layouts |
| CSS | UI styling |
| MySQL | Persistent user, message, and travel-post data |
| JDBC / MySQL Connector/J | Database connectivity |
| Java TCP sockets | Client-server communication for the travel feed and image transfer |
| Gson | JSON serialization for travel-post messages |
| Maven | Dependency and build management |

## Project structure

```text
Tourista/
├── database/
│   └── schema.sql              # Starter MySQL schema
├── docs/
│   └── screenshots/            # Add application screenshots here
├── src/
│   └── main/
│       ├── java/
│       │   ├── Main.java        # JavaFX application entry point
│       │   ├── db/              # Database connection
│       │   ├── model/           # User and travel-post models
│       │   ├── server/          # Travel feed socket server
│       │   └── ui/              # Screens and JavaFX controllers
│       └── resources/
│           ├── ui/              # FXML layouts, CSS, and UI assets
│           ├── images/          # Default images
│           └── fonts/           # Application fonts
├── .gitignore
├── pom.xml
└── README.md
```

## Prerequisites

Before running Tourista, install:

- JDK 17 or later
- Apache Maven (or use the included Maven Wrapper)
- MySQL Server
- A desktop environment supported by JavaFX

## Setup and run

### 1. Clone the repository

```bash
git clone https://github.com/ShifatMahmud0/Tourista.git
cd Tourista
```

If you choose a different repository name on GitHub, use that URL and folder name instead.

### 2. Create the database

Start MySQL, then execute the starter schema:

```bash
mysql -u root -p < database/schema.sql
```

The schema is based on the table and column names referenced by the current Java code. If your existing database has a different structure, adjust the SQL before running it.

### 3. Configure the database connection

Open:

```text
src/main/java/db/DBConnection.java
```

Update the JDBC URL, database username, and password to match your local MySQL configuration. The current application code uses a local database named `travel_app` and the default MySQL port `3306`.

**Security note:** The current login and registration implementation compares and stores passwords directly. This is not safe for real users. Use a password-hashing algorithm such as BCrypt and move database credentials out of source code before deploying or using this application with real accounts. Never commit real credentials.

### 4. Build and launch the JavaFX application

On macOS / Linux:

```bash
./mvnw clean javafx:run
```

On Windows:

```powershell
mvnw.cmd clean javafx:run
```

Alternatively, if Maven is installed globally:

```bash
mvn clean javafx:run
```

### 5. Start the travel feed server

The travel feed uses a separate TCP server listening on port `8081`. Start the server in a separate terminal before using the travel feed:

```bash
./mvnw exec:java -Dexec.mainClass=server.TravelFeedServer
```

The server and client currently use `localhost:8081`; update both ends if you run them on different machines.

Uploaded post images are stored in an `uploaded_images/` directory at runtime. This directory is intentionally excluded from Git because it contains generated user uploads.

## Screenshots

Add genuine screenshots of your running application to `docs/screenshots/`, then embed them here. Suggested screenshots:

1. Login and registration screens
2. Main chat screen with the user list
3. Private or group chat conversation
4. Travel feed with photo posts
5. User profile
6. Admin panel

Example Markdown once you add the image files:

```md
![Tourista travel feed](docs/screenshots/travel-feed.png)
```

## Current implementation notes

- The JavaFX client and travel feed server are separate entry points.
- The feed client connects to `localhost:8081`.
- MySQL is expected at `localhost:3306` by default.
- The repository includes a starter SQL schema inferred from the SQL statements in the application. Validate it against your own database before use.
- No automated test suite or production deployment configuration is included in the uploaded project.

## Future improvements

- Hash passwords and validate user input.
- Move database and server settings into environment-based configuration.
- Add connection lifecycle handling and improved error reporting.
- Add automated unit and integration tests.
- Improve server-side validation and file-upload limits.
- Add application screenshots and a short demo video.

## Author

**Shifat Mahmud**  
GitHub: [@ShifatMahmud0](https://github.com/ShifatMahmud0)

---

If you find this project useful, consider giving the repository a ⭐.
