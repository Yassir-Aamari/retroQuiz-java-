# 📁 RetroQuiz Project Structure

This document describes the organized structure of the RetroQuiz JavaFX application following standard Java/Maven conventions.

## 🎯 Project Organization

The project has been reorganized to follow industry-standard Java project structure with clear separation of concerns.

## 📂 Directory Structure

```
RetroQuiz/
├── docs/                                    # 📚 All project documentation
│   ├── ARCHITECTURE_DIAGRAM.md
│   ├── CLOUD_DATABASE_SETUP_COMPLETE.md
│   ├── IMPLEMENTATION_SUMMARY.md
│   ├── MULTIPLAYER_IMPLEMENTATION_PLAN.md
│   ├── NO_DATABASE_SETUP.md
│   ├── QUICK_START.md
│   ├── QUIZ_INTEGRATION_GUIDE.md
│   ├── QUIZ_MODULE_README.md
│   ├── SIMPLE_4_PLAYER_SETUP.md
│   └── SUPABASE_SETUP_GUIDE.md
│
├── sql/                                     # 🗄️ Database scripts
│   ├── database_schema.sql                  # SQL Server schema
│   └── supabase_schema.sql                  # Supabase/PostgreSQL schema
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── module-info.java             # Java module descriptor
│   │   │   └── com/example/retroquiz/
│   │   │       ├── HelloApplication.java    # Main application entry point
│   │   │       │
│   │   │       ├── controller/              # 🎮 JavaFX Controllers
│   │   │       │   ├── AdminDashboardController.java
│   │   │       │   ├── GuestRegistrationController.java
│   │   │       │   ├── HelloController.java
│   │   │       │   ├── HostLoginController.java
│   │   │       │   ├── LeaderboardController.java
│   │   │       │   ├── MainController.java
│   │   │       │   ├── ParticipantChoiceController.java
│   │   │       │   ├── QuizController.java
│   │   │       │   ├── QuizLobbyController.java
│   │   │       │   └── ResultController.java
│   │   │       │
│   │   │       ├── model/                   # 📊 Domain Models/Entities
│   │   │       │   ├── Player.java
│   │   │       │   ├── Question.java
│   │   │       │   └── User.java
│   │   │       │
│   │   │       ├── service/                 # 💼 Business Logic Layer
│   │   │       │   ├── PlayerService.java
│   │   │       │   ├── QuestionBank.java
│   │   │       │   ├── QuizService.java
│   │   │       │   ├── TournamentService.java
│   │   │       │   └── UserService.java
│   │   │       │
│   │   │       ├── repository/              # 🗄️ Data Access Layer
│   │   │       │   ├── CloudDatabaseConnection.java
│   │   │       │   └── DatabaseConnection.java
│   │   │       │
│   │   │       └── util/                    # 🛠️ Utility Classes
│   │   │           ├── QuizTestLauncher.java
│   │   │           └── UserDataInitializer.java
│   │   │
│   │   └── resources/
│   │       ├── fxml/                        # 🎨 FXML View Files
│   │       │   ├── admin_dashboard.fxml
│   │       │   ├── guest_registration.fxml
│   │       │   ├── host_login.fxml
│   │       │   ├── leaderboard.fxml
│   │       │   ├── participant_choice.fxml
│   │       │   ├── quiz-game.fxml
│   │       │   ├── result-screen.fxml
│   │       │   └── retroquiz.fxml
│   │       │
│   │       ├── css/                         # 🎨 Stylesheets
│   │       │   └── retro-styles.css
│   │       │
│   │       ├── images/                      # 🖼️ Image Assets
│   │       │   ├── RetroQuiz-09-12-2025.png
│   │       │   └── retro-neon.gif
│   │       │
│   │       ├── com/example/retroquiz/       # Module-specific resources
│   │       └── Database.properties          # Database configuration
│   │
│   └── test/                                # ✅ Test Directory
│       └── java/
│           └── com/example/retroquiz/
│               ├── controller/              # Controller tests
│               ├── model/                   # Model tests
│               ├── service/                 # Service tests
│               └── repository/              # Repository tests
│
├── target/                                  # 🔨 Build output (gitignored)
├── .gitignore                               # Git ignore rules
├── .mvn/                                    # Maven wrapper
├── mvnw                                     # Maven wrapper script (Unix)
├── mvnw.cmd                                 # Maven wrapper script (Windows)
├── pom.xml                                  # Maven project configuration
├── PROJECT_STRUCTURE.md                     # This file
└── README.md                                # Project README

```

## 🏗️ Package Structure Explained

### **com.example.retroquiz**
- **Root package** containing the main application class (`HelloApplication.java`)

### **com.example.retroquiz.controller**
- **JavaFX Controllers** - Handle UI events and user interactions
- Connect FXML views to business logic
- All classes ending with `*Controller.java`

### **com.example.retroquiz.model**
- **Domain Models** - Represent business entities
- POJOs (Plain Old Java Objects) with getters/setters
- Examples: `Player`, `Question`, `User`

### **com.example.retroquiz.service**
- **Business Logic Layer** - Core application logic
- Orchestrates operations between controllers and repositories
- Examples: `QuizService`, `PlayerService`, `UserService`

### **com.example.retroquiz.repository**
- **Data Access Layer** - Database connections and queries
- Handles all database interactions
- Examples: `DatabaseConnection`, `CloudDatabaseConnection`

### **com.example.retroquiz.util**
- **Utility Classes** - Helper classes and tools
- Reusable functionality across the application
- Examples: `QuizTestLauncher`, `UserDataInitializer`

## 🎯 Benefits of This Structure

✅ **Clear Separation of Concerns** - Each package has a specific responsibility  
✅ **Easy Navigation** - Developers can quickly find what they need  
✅ **Scalability** - Easy to add new features without cluttering  
✅ **Testability** - Clean structure makes unit testing straightforward  
✅ **Industry Standard** - Follows Maven/Spring Boot conventions  
✅ **Team Collaboration** - Anyone can understand the project layout  

## 📝 Naming Conventions

- **Controllers**: `*Controller.java` (e.g., `QuizController.java`)
- **Models**: Noun representing entity (e.g., `Player.java`, `Question.java`)
- **Services**: `*Service.java` (e.g., `PlayerService.java`)
- **Repositories**: `*Connection.java` or `*Repository.java`
- **FXML Files**: Lowercase with hyphens (e.g., `quiz-game.fxml`)
- **CSS Files**: Lowercase with hyphens (e.g., `retro-styles.css`)

## 🔄 Resource Path Updates

All resource paths have been updated to reflect the new structure:

### FXML Files
```java
// Old
FXMLLoader.load(getClass().getResource("/quiz-game.fxml"))

// New
FXMLLoader.load(getClass().getResource("/fxml/quiz-game.fxml"))
```

### Images
```java
// Old
getClass().getResource("/retro-neon.gif")

// New
getClass().getResource("/images/retro-neon.gif")
```

### CSS in FXML
```xml
<!-- Old -->
<stylesheets>
    <URL value="@retro-styles.css" />
</stylesheets>

<!-- New -->
<stylesheets>
    <URL value="@../css/retro-styles.css" />
</stylesheets>
```

## 🚀 Getting Started

After this reorganization:

1. **Clean and rebuild** the project:
   ```bash
   mvn clean install
   ```

2. **Run the application**:
   ```bash
   mvn javafx:run
   ```

3. **All imports and paths** have been automatically updated

## 📚 Documentation

All documentation has been moved to the `/docs` folder:
- Architecture diagrams
- Setup guides
- Implementation plans
- Quick start guides

## 🗄️ Database Scripts

SQL scripts are now in the `/sql` folder:
- `database_schema.sql` - For SQL Server
- `supabase_schema.sql` - For Supabase/PostgreSQL

## ✨ What Changed?

1. ✅ Created organized package structure (controller, model, service, repository, util)
2. ✅ Moved all Java files to appropriate packages
3. ✅ Updated all package declarations
4. ✅ Fixed all import statements
5. ✅ Organized resources into fxml/, css/, images/ subdirectories
6. ✅ Updated all FXML controller references
7. ✅ Updated all resource paths in Java code
8. ✅ Updated CSS paths in FXML files
9. ✅ Moved documentation to /docs folder
10. ✅ Moved SQL scripts to /sql folder
11. ✅ Created test directory structure
12. ✅ Updated module-info.java exports
13. ✅ Added error logs to .gitignore

---

**Last Updated**: December 23, 2025  
**Project**: RetroQuiz JavaFX Application  
**Version**: 1.0-SNAPSHOT
