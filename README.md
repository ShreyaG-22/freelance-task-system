# Freelance Micro-Task Management System

## Project Description

Freelance Micro-Task Management System is a Core Java mini project for managing small freelance tasks.
Clients can post tasks and accept applications. Freelancers can apply for open tasks and complete assigned work.
An administrator can view users and tasks. Java Swing provides the interface, and JDBC connects the application to MySQL.

## Technologies Used

- Java (Core Java and Swing)
- JDBC
- MySQL
- MySQL Connector/J
- Visual Studio Code

## Features

### Client

- Register and log in
- Post, edit, delete, and view tasks
- Accept or reject freelancer applications
- Mark assigned tasks as completed
- Give feedback for completed tasks
- View notifications and export task reports

### Freelancer

- Register and log in
- View and search open tasks
- Apply for tasks
- View applications and assigned work
- View reviews and average rating
- View notifications and export work reports

### Admin

- View all registered users
- View all tasks
- Delete tasks
- Export all-task reports
- View the last exported report

## Folder Structure

```text
FreelanceTaskSystem/
|-- src/
|   |-- Main.java
|   |-- model/
|   |-- database/
|   |-- dao/
|   |-- ui/
|   |-- exception/
|   `-- util/
|-- lib/
|   `-- mysql-connector-j-26.10.0.jar
|-- sql/
|   `-- schema.sql
|-- reports/
`-- README.md
```

- `src/Main.java` starts the Swing application.
- `src/model` contains the user, task, application, review, and notification classes.
- `src/database` contains the MySQL connection code.
- `src/dao` contains database operations.
- `src/ui` contains the Swing screens and dashboards.
- `src/exception` contains the custom login exception.
- `src/util` contains report writing and notification thread classes.
- `lib` contains the MySQL Connector/J jar.
- `sql` contains the database schema and sample data.
- `reports` stores exported text reports.

## Setup

1. Install JDK 17 or a newer compatible Java version.
2. Install MySQL Server and MySQL Workbench.
3. Open MySQL Workbench and run `sql/schema.sql`.
4. Open [DBConnection.java](src/database/DBConnection.java) and change `PASSWORD` from `"1234"` or `"your_password_here"` to your MySQL password.
5. Open the project root folder `FreelanceTaskSystem` in Visual Studio Code.
6. Add the jar from `lib` to **Java Projects > Referenced Libraries**:
   - Open the Java Projects view.
   - Expand **Referenced Libraries**.
   - Click `+` and select `lib/mysql-connector-j-26.10.0.jar`.
7. Make sure the `.vscode/settings.json` file also includes:

```json
{
    "java.project.referencedLibraries": [
        "lib/**/*.jar"
    ]
}
```

## How to Run

1. Open [Main.java](src/Main.java).
2. Start MySQL Server.
3. Click **Run** above the `main` method, or press `Ctrl+F5`.
4. The login window will open.

You can also run `Main.java` from the VS Code Java Projects view.

## Test Login Accounts

| Role | Email | Password |
|---|---|---|
| Admin | admin@mail.com | admin123 |
| Client | rahul@mail.com | pass123 |
| Freelancer | amit@mail.com | pass123 |

## Core Java Concepts Used

- **Classes and objects:** The model package classes such as `User`, `Task`, and `Application` represent real project data.
- **Encapsulation:** Private fields with public getters and setters protect model data.
- **Inheritance:** `Client`, `Freelancer`, and `Admin` extend the `User` class.
- **Overloading:** `TaskDAO.getTasks()` and `TaskDAO.getTasks(int clientId)` use method overloading.
- **Overriding:** Child classes override `getDashboardTitle()`, and model classes override `toString()`.
- **Abstraction:** `User` is an abstract class, and its subclasses implement `getDashboardTitle()`.
- **Polymorphism:** `User` variables can refer to `Client`, `Freelancer`, or `Admin` objects.
- **Interface:** `Reportable` declares `toReportLine()`, which `Task` implements.
- **Exception handling:** DAO and UI code catches `SQLException`, `IOException`, and validation-related errors.
- **Custom exception:** `InvalidLoginException` represents invalid email or password login attempts.
- **Packages:** Classes are organized into `model`, `database`, `dao`, `ui`, `exception`, and `util`.
- **ArrayList:** DAO classes use `ArrayList` to return and display lists of tasks, users, applications, reviews, and notifications.
- **Multithreading:** `NotificationThread` checks unread notifications in a background thread.
- **JDBC:** DAO classes use `Connection`, `PreparedStatement`, and `ResultSet` for MySQL operations.
- **File handling:** `ReportWriter` exports and reads task reports using file and buffered streams.

## Known Limitations

- Passwords are stored as plain text in the database.
- The project does not include a real payment system.
- The database is intended to run on a single local MySQL server.
