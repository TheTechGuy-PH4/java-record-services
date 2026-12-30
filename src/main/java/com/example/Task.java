package com.example;

public final class Task {
    private final String id;
    private String taskName;
    private String taskDesc;

    public Task(String id, String taskName, String taskDesc) {
        this.id = Validation.text(id, 10, "ID");
        setTaskName(taskName);
        setTaskDesc(taskDesc);
    }
    public String getId() { return id; }
    public String getTaskName() { return taskName; }
    public void setTaskName(String value) { taskName = Validation.text(value, 20, "taskName"); }
    public String getTaskDesc() { return taskDesc; }
    public void setTaskDesc(String value) { taskDesc = Validation.text(value, 50, "taskDesc"); }
    Task copy() { return new Task(id, taskName, taskDesc); }
    @Override public String toString() { return "Task[" + id + ", " + taskName + "]"; }
}
