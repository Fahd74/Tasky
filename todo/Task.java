package Tasky.todo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Task {
    private String title;
    private Priority priority;
    private LocalDate dueDate;
    private boolean completed;
    private String id;

    // Backend integration fields
    private Long backendId; // ID from backend database
    private String description; // Description field from backend

    public enum Priority {
        LOW("Low"),
        MEDIUM("Medium"),
        HIGH("High");

        private final String displayName;

        Priority(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public Task(String title, Priority priority, LocalDate dueDate) {
        this.title = title;
        this.priority = priority;
        this.dueDate = dueDate;
        this.completed = false;
        this.id = java.util.UUID.randomUUID().toString();
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getBackendId() {
        return backendId;
    }

    public void setBackendId(Long backendId) {
        this.backendId = backendId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Helper methods
    public String getFormattedDueDate() {
        if (dueDate == null) {
            return "No Due Date";
        }

        LocalDate today = LocalDate.now();
        if (dueDate.equals(today)) {
            return "Due: Today";
        } else if (dueDate.equals(today.plusDays(1))) {
            return "Due: Tomorrow";
        } else if (dueDate.isBefore(today)) {
            return "Due: Overdue";
        } else if (dueDate.isBefore(today.plusWeeks(1))) {
            return "Due: This Week";
        } else if (dueDate.isBefore(today.plusWeeks(2))) {
            return "Due: Next Week";
        } else {
            return "Due: " + dueDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
        }
    }

    public String getPriorityStyleClass() {
        switch (priority) {
            case HIGH:
                return "priority-high";
            case MEDIUM:
                return "priority-medium";
            case LOW:
                return "priority-low";
            default:
                return "";
        }
    }

    @Override
    public String toString() {
        return title;
    }
}
