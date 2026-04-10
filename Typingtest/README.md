# Typing Test JavaFX Project

This is a complete JavaFX typing test system with MySQL persistence, multiple test modes, training mode, result history, deletion support, and performance analytics.

## Core Features

- Dashboard for user selection and navigation
- Typing test modes:
  - Timed
  - Word Count
  - Custom
- Real-time WPM, accuracy, timer, and progress updates
- Training mode with Easy, Medium, and Hard difficulty levels
- Automatic result storage in MySQL
- History table with delete support
- Analytics chart using JavaFX `LineChart`

## Design Patterns Used

- Singleton: `DatabaseConnection`
- Observer: `TypingObserver` and `TypingSubject` for live stats
- Strategy: `TimedModeStrategy`, `WordCountModeStrategy`, `CustomModeStrategy`
- State: `StartState`, `RunningState`, `EndState`

## Project Structure

```text
src/
├── controller/
├── dao/
├── model/
├── service/
├── util/
├── view/
└── Main.java
```

## Database Setup

1. Install MySQL Server and start the service.
2. Run [`database.sql`](/c:/TYping%20test/Typingtest/database.sql).
3. Download MySQL Connector/J and place the jar inside `lib/`.
4. Open [DatabaseConnection.java](/c:/TYping%20test/Typingtest/src/util/DatabaseConnection.java) and set:

```java
private static final String URL = "jdbc:mysql://localhost:3306/typing_test_db?useSSL=false&serverTimezone=UTC";
private static final String USERNAME = "root";
private static final String PASSWORD = "password";
```

## JavaFX Setup

This workspace already points to JavaFX in `.vscode/settings.json` and `.vscode/launch.json`.

Use these VM options if you need to configure them manually:

```text
--module-path "C:/javafx-sdk-25.0.2/lib" --add-modules javafx.controls,javafx.fxml
```

## Run In VS Code

1. Install the Java Extension Pack.
2. Ensure JavaFX SDK is installed at `C:/javafx-sdk-25.0.2` or update the paths in `.vscode`.
3. Place the MySQL Connector/J jar in `lib/`.
4. Open [Main.java](/c:/TYping%20test/Typingtest/src/Main.java).
5. Run `Main`.

## Run In IntelliJ IDEA

1. Open the project.
2. Mark `src` as the source root if IntelliJ does not detect it.
3. Add JavaFX SDK jars and the MySQL connector jar to project libraries.
4. Create a run configuration with main class `Main`.
5. Add VM options:

```text
--module-path "C:/javafx-sdk-25.0.2/lib" --add-modules javafx.controls,javafx.fxml
```

## Screen Descriptions

- Dashboard: create or select users, then open the test, training, or history screens.
- Typing Test: choose a mode, set time and word target values, type against the generated passage, and save the result.
- Training Screen: choose difficulty and practice with a timed training prompt.
- Results History: review stored attempts, delete records, and inspect recent WPM and accuracy trends.

## Notes

- Tables are created automatically on startup if they do not already exist.
- Sample users are inserted automatically when the `users` table is empty.
- The main code change normally required is updating the MySQL credentials in `DatabaseConnection.java`.
