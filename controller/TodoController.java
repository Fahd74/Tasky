package Tasky.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import Tasky.todo.Task;
import Tasky.service.TodoApiService;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TodoController {

    @FXML
    private VBox taskContainer;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Label progressPercentage;
    @FXML
    private ComboBox<String> sortComboBox;

    private ObservableList<Task> tasks = FXCollections.observableArrayList();
    private Stage primaryStage;
    private TodoApiService todoApiService;
    private static final String API_BASE_URL = "http://localhost:8080";

    @FXML
    public void initialize() {
        // Initialize API service
        todoApiService = new TodoApiService(API_BASE_URL);

        // Load todos from backend
        loadTodosFromApi();
        updateTaskDisplay();
        updateProgress();

        // Set up sort combo box
        sortComboBox.getItems().addAll("Sort by Priority", "Sort by Due Date", "Sort Alphabetically");
        sortComboBox.getSelectionModel().selectFirst();
        sortComboBox.setOnAction(e -> sortTasks());
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    private void addSampleTasks() {
        tasks.add(new Task("Complete project proposal", Task.Priority.HIGH, LocalDate.now()));
        tasks.add(new Task("Review design mockups", Task.Priority.MEDIUM, LocalDate.now().plusDays(1)));
        tasks.add(new Task("Schedule team meeting", Task.Priority.LOW, LocalDate.now().plusWeeks(1)));
        tasks.add(new Task("Research competitor analysis", Task.Priority.MEDIUM, null));

        // Mark one task as completed
        tasks.get(1).setCompleted(true);
    }

    /**
     * Load todos from backend API
     */
    private void loadTodosFromApi() {
        try {
            List<Task> apiTasks = todoApiService.getAllTodos();
            tasks.clear();
            tasks.addAll(apiTasks);
        } catch (Exception e) {
            showError("Failed to load todos from server", e);
        }
    }

    @FXML
    private void showAddTaskDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(primaryStage);
        dialog.setTitle("Add New Task");

        VBox dialogContent = new VBox(16);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setStyle("-fx-background-color: #ffffff;");

        // Task title field
        VBox titleField = new VBox(8);
        Label titleLabel = new Label("Task Title");
        titleLabel.getStyleClass().add("form-label");
        TextField titleInput = new TextField();
        titleInput.getStyleClass().add("form-input");
        titleInput.setPromptText("Enter task title...");
        titleField.getChildren().addAll(titleLabel, titleInput);

        // Priority field
        VBox priorityField = new VBox(8);
        Label priorityLabel = new Label("Priority");
        priorityLabel.getStyleClass().add("form-label");
        ComboBox<Task.Priority> priorityCombo = new ComboBox<>();
        priorityCombo.getStyleClass().add("form-combo");
        priorityCombo.getItems().addAll(Task.Priority.values());
        priorityCombo.setValue(Task.Priority.MEDIUM);
        priorityField.getChildren().addAll(priorityLabel, priorityCombo);

        // Due date field
        VBox dueDateField = new VBox(8);
        Label dueDateLabel = new Label("Due Date (Optional)");
        dueDateLabel.getStyleClass().add("form-label");
        DatePicker dueDatePicker = new DatePicker();
        dueDatePicker.getStyleClass().add("form-input");
        dueDateField.getChildren().addAll(dueDateLabel, dueDatePicker);

        dialogContent.getChildren().addAll(titleField, priorityField, dueDateField);

        // Buttons
        HBox buttonBox = new HBox(12);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        Button cancelButton = new Button("Cancel");
        cancelButton.getStyleClass().addAll("dialog-button", "secondary");
        Button addButton = new Button("Add Task");
        addButton.getStyleClass().addAll("dialog-button", "primary");

        cancelButton.setOnAction(e -> dialog.close());
        addButton.setOnAction(e -> {
            String title = titleInput.getText().trim();
            if (title.isEmpty()) {
                showAlert("Please enter a task title.");
                return;
            }

            Task.Priority priority = priorityCombo.getValue();
            LocalDate dueDate = dueDatePicker.getValue();

            Task newTask = new Task(title, priority, dueDate);
            // Save to backend
            try {
                Task savedTask = todoApiService.createTodo(newTask);
                tasks.add(savedTask);
                updateTaskDisplay();
                updateProgress();
            } catch (Exception ex) {
                showError("Failed to create todo", ex);
            }
            dialog.close();
        });

        buttonBox.getChildren().addAll(cancelButton, addButton);
        dialogContent.getChildren().add(buttonBox);

        Scene dialogScene = new Scene(dialogContent);
        dialogScene.getStylesheets().add(getClass().getResource("../style/style.css").toExternalForm());
        dialog.setScene(dialogScene);
        dialog.setResizable(false);
        dialog.showAndWait();
    }

    private void updateTaskDisplay() {
        taskContainer.getChildren().clear();

        List<Task> sortedTasks = getSortedTasks();

        for (Task task : sortedTasks) {
            HBox taskItem = createTaskItem(task);
            taskContainer.getChildren().add(taskItem);
        }
    }

    private HBox createTaskItem(Task task) {
        // Main task card container
        HBox taskItem = new HBox(16);
        taskItem.getStyleClass().add("task-card");
        taskItem.setAlignment(Pos.CENTER_LEFT);

        // Make the task card clickable to edit
        taskItem.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) { // Single click
                showEditTaskDialog(task);
            }
        });

        // Checkbox
        CheckBox checkbox = new CheckBox();
        checkbox.getStyleClass().add("task-checkbox");
        checkbox.setSelected(task.isCompleted());
        checkbox.setOnAction(e -> {
            task.setCompleted(checkbox.isSelected());
            updateTaskDisplay();
            updateProgress();
        });

        VBox taskContent = new VBox(4);
        taskContent.getStyleClass().add("task-content");
        taskContent.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(taskContent, javafx.scene.layout.Priority.ALWAYS);

        // Task title
        Label titleLabel = new Label(task.getTitle());
        titleLabel.getStyleClass().add("task-title");
        if (task.isCompleted()) {
            titleLabel.getStyleClass().add("completed");
        }

        // Due date
        Label dueDateLabel = new Label();
        if (task.getDueDate() != null) {
            dueDateLabel.setText("Due: " + task.getDueDate().toString());
        }
        dueDateLabel.getStyleClass().add("task-due-date");

        // Add title and due date to the content
        taskContent.getChildren().addAll(titleLabel, dueDateLabel);

        // Priority tag
        Label priorityLabel = new Label(task.getPriority().toString());
        priorityLabel.getStyleClass().addAll("priority-tag", "priority-" + task.getPriority().toString().toLowerCase());

        // Delete button
        Button deleteButton = new Button("❌"); // Trash can emoji
        deleteButton.getStyleClass().add("delete-button");
        deleteButton.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Task");
            alert.setHeaderText("Delete Task");
            alert.setContentText("Are you sure you want to delete this task?");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    // Delete from backend
                    try {
                        if (task.getBackendId() != null) {
                            todoApiService.deleteTodo(task.getBackendId());
                        }
                        tasks.remove(task);
                        updateTaskDisplay();
                        updateProgress();
                    } catch (Exception ex) {
                        showError("Failed to delete todo", ex);
                    }
                }
            });
        });

        // Add all elements to the task item
        taskItem.getChildren().addAll(checkbox, taskContent, priorityLabel, deleteButton);
        return taskItem;
    }

    private void showEditTaskDialog(Task task) {
        Stage dialog = new Stage();
        dialog.initOwner(primaryStage);
        dialog.setTitle("Edit Task");

        VBox dialogContent = new VBox(16);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setStyle("-fx-background-color: #ffffff;");

        // Task title field
        VBox titleField = new VBox(8);
        Label titleLabel = new Label("Task Title");
        titleLabel.getStyleClass().add("form-label");
        TextField titleInput = new TextField(task.getTitle());
        titleInput.getStyleClass().add("form-input");
        titleField.getChildren().addAll(titleLabel, titleInput);

        // Priority field
        VBox priorityField = new VBox(8);
        Label priorityLabel = new Label("Priority");
        priorityLabel.getStyleClass().add("form-label");
        ComboBox<Task.Priority> priorityCombo = new ComboBox<>();
        priorityCombo.getStyleClass().add("form-combo");
        priorityCombo.getItems().addAll(Task.Priority.values());
        priorityCombo.setValue(task.getPriority());
        priorityField.getChildren().addAll(priorityLabel, priorityCombo);

        // Due date field
        VBox dueDateField = new VBox(8);
        Label dueDateLabel = new Label("Due Date (Optional)");
        dueDateLabel.getStyleClass().add("form-label");
        DatePicker dueDatePicker = new DatePicker(task.getDueDate());
        dueDatePicker.getStyleClass().add("form-input");
        dueDateField.getChildren().addAll(dueDateLabel, dueDatePicker);

        dialogContent.getChildren().addAll(titleField, priorityField, dueDateField);

        // Buttons
        HBox buttonBox = new HBox(12);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        Button cancelButton = new Button("Cancel");
        cancelButton.getStyleClass().addAll("dialog-button", "secondary");
        Button saveButton = new Button("Save Changes");
        saveButton.getStyleClass().addAll("dialog-button", "primary");

        cancelButton.setOnAction(e -> dialog.close());
        saveButton.setOnAction(e -> {
            String title = titleInput.getText().trim();
            if (title.isEmpty()) {
                showAlert("Please enter a task title.");
                return;
            }

            task.setTitle(title);
            task.setPriority(priorityCombo.getValue());
            task.setDueDate(dueDatePicker.getValue());

            // Update in backend
            try {
                if (task.getBackendId() != null) {
                    todoApiService.updateTodo(task);
                }
                updateTaskDisplay();
                updateProgress();
            } catch (Exception ex) {
                showError("Failed to update todo", ex);
            }
            dialog.close();
        });

        buttonBox.getChildren().addAll(cancelButton, saveButton);
        dialogContent.getChildren().add(buttonBox);

        Scene dialogScene = new Scene(dialogContent);
        dialogScene.getStylesheets().add(getClass().getResource("../style/style.css").toExternalForm());
        dialog.setScene(dialogScene);
        dialog.setResizable(false);
        dialog.showAndWait();
    }

    // private void deleteTask(Task task) {
    // Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    // alert.setTitle("Delete Task");
    // alert.setHeaderText("Are you sure you want to delete this task?");
    // alert.setContentText("This action cannot be undone.");
    //
    // if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
    // tasks.remove(task);
    // updateTaskDisplay();
    // updateProgress();
    // }
    // }

    private void sortTasks() {
        updateTaskDisplay();
    }

    private List<Task> getSortedTasks() {
        String sortBy = sortComboBox.getValue();
        if (sortBy == null) {
            sortBy = "Sort by Priority";
        }

        switch (sortBy) {
            case "Sort by Priority":
                return tasks.stream()
                        .sorted(Comparator.comparing(Task::getPriority).reversed())
                        .collect(Collectors.toList());
            case "Sort by Due Date":
                return tasks.stream()
                        .sorted(Comparator
                                .comparing(task -> task.getDueDate() == null ? LocalDate.MAX : task.getDueDate()))
                        .collect(Collectors.toList());
            case "Sort Alphabetically":
                return tasks.stream()
                        .sorted(Comparator.comparing(Task::getTitle))
                        .collect(Collectors.toList());
            default:
                return tasks;
        }
    }

    private void updateProgress() {
        if (tasks.isEmpty()) {
            progressBar.setProgress(0.0);
            progressPercentage.setText("0%");
            return;
        }

        long completedCount = tasks.stream().mapToLong(task -> task.isCompleted() ? 1 : 0).sum();
        double progress = (double) completedCount / tasks.size();

        progressBar.setProgress(progress);
        progressPercentage.setText(String.format("%.0f%%", progress * 100));
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message, Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(message);
        alert.setContentText(e.getMessage());
        e.printStackTrace(); // Log to console
        alert.showAndWait();
    }

    // Navigation methods (placeholder for future features)
    @FXML
    private void showTasks() {
        // Already on tasks page
    }

    @FXML
    private void showPomodoro() {
        showAlert("Pomodoro feature coming soon!");
    }

    @FXML
    private void showGoals() {
        showAlert("Goals feature coming soon!");
    }

    @FXML
    private void showSettings() {
        showAlert("Settings feature coming soon!");
    }
}