package gr.aueb.Ticketing_System_AUEB.domain;

public class Task {

    private String description;
    private Boolean isCompleted;

    /**
     * Default constructor of Task
     */
    public Task(){

    }

    /**
     * Helper constructor of Task
     * @param description Task's Description
     * @param isCompleted Checks if the task is completed
     */
    public Task(String description, Boolean isCompleted) {
        setDescription(description); // Use setter to enforce description validation
        this.isCompleted = isCompleted;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description == null) {
            throw new IllegalArgumentException("Description cannot be null");
        }
        this.description = description;
    }

    public Boolean getCompleted() {
        return isCompleted;
    }

    public void setCompleted(Boolean completed) {
        isCompleted = completed;
    }
}
