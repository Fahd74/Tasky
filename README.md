# Tasky (FocusFlow)

Tasky is a modern task management application built with JavaFX. It helps you organize your daily tasks, track progress, and stay focused.

## Features

- **Task Management**: Create, read, update, and delete tasks.
- **Prioritization**: Assign priority levels (HIGH, MEDIUM, LOW) to tasks.
- **Due Dates**: Set due dates for your tasks.
- **Sorting**: Sort tasks by Priority, Due Date, or Alphabetically.
- **Progress Tracking**: Visual progress bar showing your completion rate.
- **Backend Integration**: Connects to a REST API for data persistence.

## Prerequisites

- **Java Development Kit (JDK)**: Version 21 or higher.
- **JavaFX SDK**: Version 21 or higher.
- **Backend API**: A running instance of the Tasky backend API (default: `http://localhost:8080`).

## Project Structure

- `Main.java`: The entry point of the application.
- `controller/`: Contains the JavaFX controllers (e.g., `TodoController.java`) handling UI logic.
- `fxml/`: Contains the FXML files defining the user interface.
- `style/`: Contains CSS files for styling the application.
- `service/`: Contains services for API communication (`ApiService.java`, `TodoApiService.java`).
- `todo/`: Contains the data models (e.g., `Task.java`).
- `lib/`: Contains external libraries (e.g., `json-20240303.jar`).

## How to Run

1.  **Configure JavaFX Path**:
    Open `build_and_run_with_api.bat` and ensure the `JAVAFX_LIB` variable points to your JavaFX SDK `lib` directory.
    ```bat
    set "JAVAFX_LIB=C:\Src\javafx-sdk-21.0.9\lib"
    ```

2.  **Start the Backend**:
    Ensure your backend API server is running on `http://localhost:8080`.

3.  **Run the Application**:
    Execute the batch script to compile and run the application:
    ```cmd
    build_and_run_with_api.bat
    ```

## Configuration

- **API URL**: The base URL for the API is configured in `TodoController.java`.
- **Authentication**: Currently uses a hardcoded JWT token in `TodoApiService.java` for testing purposes.

