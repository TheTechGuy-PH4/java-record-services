package com.example;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Single-process, in-memory service. Returned records are independent copies. */
public final class TaskService {
    private final Map<String, Task> data = new LinkedHashMap<>();
    public boolean addTask(String id, String taskName, String taskDesc) {
        Task candidate = new Task(id, taskName, taskDesc);
        return data.putIfAbsent(id, candidate) == null;
    }
    public boolean deleteTask(String id) { return data.remove(Validation.text(id, 10, "ID")) != null; }
    public Optional<Task> find(String id) {
        return Optional.ofNullable(data.get(Validation.text(id, 10, "ID"))).map(Task::copy);
    }
    public List<Task> list() { return data.values().stream().map(Task::copy).toList(); }
    public int size() { return data.size(); }
    public boolean updateTaskName(String id, String value) {
        Task item = data.get(Validation.text(id, 10, "ID"));
        if (item == null) return false;
        item.setTaskName(value);
        return true;
    }
    public boolean updateTaskDescription(String id, String value) {
        Task item = data.get(Validation.text(id, 10, "ID"));
        if (item == null) return false;
        item.setTaskDesc(value);
        return true;
    }
    public void printTasks() { list().forEach(System.out::println); }
}
