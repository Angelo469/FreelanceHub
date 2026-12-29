# FreelanceHub

A JavaFX desktop application for organizing freelancer records and international projects. The current implementation focuses on freelancer management; project and assignment screens and several planned workflows are still in progress.

## Current scope

- Create, view, update, and delete freelancer records
- Validate form input and show feedback in the JavaFX interface
- Persist data in MySQL through JDBC
- Separate model, repository, controller, and FXML view code

## Tech stack

- Java 21
- JavaFX 21
- MySQL
- JDBC
- Maven

## Run locally

Requirements: JDK 21+, MySQL 8+, and Maven.

1. Clone the repository.
2. Create the `freelancehub` database and run the SQL scripts in the `database` folder.
3. Configure the local database connection in the repository connection class.
4. Start the application from the `Main` class in your IDE, or use the Maven wrapper if configured for your environment.

```bash
git clone https://github.com/Angelo469/FreelanceHub.git
cd FreelanceHub
```

## In progress

Project and assignment management, navigation between screens, and additional validation and reporting features remain planned. The README will be updated as those workflows become available.

This is a learning project for practicing Java, JavaFX, MVC-style organization, and relational database integration.
