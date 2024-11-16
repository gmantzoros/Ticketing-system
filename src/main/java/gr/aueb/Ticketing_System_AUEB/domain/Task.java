package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) //Auto-increment for primary key
    private Integer id;

    @ManyToOne //Many Tasks are associated with One Ticket
    @JoinColumn(name = "ticket_id") //Foreign key column
    private Ticket ticket;

    @OneToMany //Assuming each task can have multiple previous tasks (domain model)
    @JoinColumn(name = "current_task_id") // Foreign key column in the "previous task" table
    private Set<Task> previousTasks = new HashSet<>();

    @Column(name = "description", nullable = false) // Maps the "description" column, not null
    private String description;

    @Column(name = "is_completed", nullable = false) // Maps the "isCompleted" column, not null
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

    @Override
    public boolean equals(Object obj) {
        // Ensure no two Task objects are considered equal unless they are the same reference
        return this == obj;
    }

    @Override
    public int hashCode() {
        // Ensure a unique hash code for each instance
        return System.identityHashCode(this); // Uses memory address as hash code
    }
}
