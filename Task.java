package task;

public abstract class Task {
    protected String description;
    protected boolean completed;
    protected boolean priority;



    public Task(String description) {
        this.description = description;
        this.completed = false;
        this.priority = false;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public boolean isPriority() { return priority; }
    public void setPriority(boolean priority) { this.priority = priority; }

    public abstract String getCategory();
}
