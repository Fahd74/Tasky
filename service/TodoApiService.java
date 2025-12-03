package Tasky.service;

import Tasky.todo.Task;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for Todo API operations.
 * Handles communication with the backend Todo endpoints.
 * 
 * FOR TESTING: Uses hardcoded JWT token
 * Test credentials: fahd@gmail.com / 123456
 */
public class TodoApiService {
    private final ApiService apiService;

    // HARDCODED TOKEN FOR TESTING - Replace with proper auth later
    private static final String JWT_TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJmYWhkQGdtYWlsLmNvbSIsImlhdCI6MTc2NDc5MDMxNX0.JcigiPE6X4ChMwn-SL9ITQ3k5Ujw7qWhC7E1cQFpJvU";

    public TodoApiService(String baseUrl) {
        this.apiService = new ApiService(baseUrl);
    }

    /**
     * Get all todos for the authenticated user
     */
    public List<Task> getAllTodos() throws Exception {
        String response = apiService.get("/todo", JWT_TOKEN);
        return parseTodosFromResponse(response);
    }

    /**
     * Create a new todo
     */
    public Task createTodo(Task task) throws Exception {
        String jsonBody = taskToJson(task);
        String response = apiService.post("/todo", jsonBody, JWT_TOKEN);
        return parseTaskFromResponse(response);
    }

    /**
     * Update an existing todo
     */
    public Task updateTodo(Task task) throws Exception {
        if (task.getBackendId() == null) {
            throw new IllegalArgumentException("Cannot update task without backend ID");
        }

        String jsonBody = taskToJson(task);
        String response = apiService.put("/todo/" + task.getBackendId(), jsonBody, JWT_TOKEN);
        return parseTaskFromResponse(response);
    }

    /**
     * Delete a todo
     */
    public void deleteTodo(Long todoId) throws Exception {
        apiService.delete("/todo/" + todoId, JWT_TOKEN);
    }

    /**
     * Parse list of todos from API response
     * Expected format:
     * {"status":"success","message":"...","data":[{todo1},{todo2},...]}
     */
    private List<Task> parseTodosFromResponse(String jsonResponse) {
        List<Task> tasks = new ArrayList<>();

        JSONObject response = new JSONObject(jsonResponse);
        String status = response.getString("status");

        if (!"success".equals(status)) {
            throw new RuntimeException("API Error: " + response.optString("message", "Unknown error"));
        }

        JSONArray todosArray = response.getJSONArray("data");

        for (int i = 0; i < todosArray.length(); i++) {
            JSONObject todoJson = todosArray.getJSONObject(i);
            tasks.add(jsonToTask(todoJson));
        }

        return tasks;
    }

    /**
     * Parse single task from API response
     * Expected format: {"status":"success","message":"...","data":{todo}}
     */
    private Task parseTaskFromResponse(String jsonResponse) {
        JSONObject response = new JSONObject(jsonResponse);
        String status = response.getString("status");

        if (!"success".equals(status)) {
            throw new RuntimeException("API Error: " + response.optString("message", "Unknown error"));
        }

        JSONObject todoJson = response.getJSONObject("data");
        return jsonToTask(todoJson);
    }

    /**
     * Convert backend Todo JSON to frontend Task object
     */
    private Task jsonToTask(JSONObject json) {
        Long id = json.getLong("id");
        String title = json.getString("title");
        String description = json.optString("description", "");
        boolean completed = json.getBoolean("completed");

        // Parse priority and dueDate from backend
        String priorityStr = json.optString("priority", "MEDIUM");
        Task.Priority priority;
        try {
            priority = Task.Priority.valueOf(priorityStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            priority = Task.Priority.MEDIUM; // Default if invalid
        }

        java.time.LocalDate dueDate = null;
        String dueDateStr = json.optString("dueDate", null);
        if (dueDateStr != null && !dueDateStr.isEmpty()) {
            try {
                dueDate = java.time.LocalDate.parse(dueDateStr);
            } catch (Exception e) {
                // Invalid date format, keep null
            }
        }

        // Create task with all fields
        Task task = new Task(title, priority, dueDate);
        task.setBackendId(id);
        task.setDescription(description);
        task.setCompleted(completed);

        return task;
    }

    /**
     * Convert frontend Task to JSON for API request
     */
    private String taskToJson(Task task) {
        JSONObject json = new JSONObject();
        json.put("title", task.getTitle());
        json.put("description", task.getDescription() != null ? task.getDescription() : "");
        json.put("completed", task.isCompleted());

        // Add priority and dueDate
        json.put("priority", task.getPriority().toString());

        if (task.getDueDate() != null) {
            json.put("dueDate", task.getDueDate().toString()); // ISO-8601 format
        }

        return json.toString();
    }
}
