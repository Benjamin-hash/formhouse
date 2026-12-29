# Formhouse

Desktop school desk for **Primary (1–6) and JHS (1–3)**. No senior high.

Several office PCs can share one SQLite register by setting the same `db.path` on every machine.

## Open in IntelliJ

1. **File → Open** and select the `formhouse` folder (the one that contains `pom.xml`).
2. Trust the project and let Maven import.
3. Install a JDK 17+ if prompted.
4. Run `com.formhouse.App`  
   or use the Maven tool window: `javafx:run`.

## Demo logins

| User    | Password    | Role    |
|---------|-------------|---------|
| admin   | admin123    | ADMIN   |
| teacher | teacher123  | TEACHER |

## Shared network database

Edit `src/main/resources/formhouse.properties`:

```properties
# Same path on every PC
db.path=\\\\SERVER\\Formhouse\\school.db
```

Leave `db.path` blank for a private file at `~/.formhouse/school.db`.

## Layout

```text
formhouse/
├── pom.xml
├── src/main/java/com/formhouse/
│   ├── App.java                 # JavaFX start
│   ├── Launcher.java            # jar entry
│   ├── config/Settings.java     # school name + db path
│   ├── db/Database.java         # schema + seed
│   ├── model/                   # User, Student, SchoolClass
│   ├── dao/                     # UserDao, StudentDao, ClassDao
│   ├── service/GradeCalculator  # class 30 + exam 70
│   ├── controller/              # Login, Shell
│   └── util/PasswordUtils.java  # BCrypt
└── src/main/resources/
    ├── formhouse.properties
    ├── fxml/login.fxml
    ├── fxml/shell.fxml
    └── css/app.css
```

## Next modules to build

Attendance, grades entry, fees billing, report cards, teacher accounts, settings screen.
