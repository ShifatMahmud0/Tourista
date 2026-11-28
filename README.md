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
