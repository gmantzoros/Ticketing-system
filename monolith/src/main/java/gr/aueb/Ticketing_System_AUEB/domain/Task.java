package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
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


    // Getters & Setters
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

    public void setId(int newId) {
        id = newId;
    }
    public Integer getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public Set<Task> getPreviousTasks() {
        return previousTasks;
    }

    public void setPreviousTasks(Set<Task> previousTasks) {
        this.previousTasks = previousTasks;
    }

    // Equals & hash Code

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return Objects.equals(getId(), task.getId()) && Objects.equals(getTicket(), task.getTicket()) && Objects.equals(getDescription(), task.getDescription());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getTicket(), getDescription());
    }

    //Additional Functionality

    /**
     * Adds a task to the prerequisites
     * @param task The task to be added
     */
    public void addPrerequisiteTask(Task task){
        if(task==null) throw new IllegalArgumentException("Task cannot be null");
        previousTasks.add(task); //it will not be added if it already exists
    }

    /**
     * Removes a task from the prerequisites
     * @param task The task to be added
     */
    public void removePrerequisiteTask(Task task){
        if(task==null) throw new IllegalArgumentException("Task cannot be null");
        if(previousTasks.isEmpty()) return;
        previousTasks.remove(task);
    }


    /**
     * Evaluates whether a task can be completed, based on the state of its prerequisites
     * @return If the task can be completed
     */
    public boolean canCompleteTask(){

        //to close a task all task that it depends on must also be closed
        for (Task task : previousTasks){
            if(!task.getCompleted()) return false; //if even one prerequisite is not completed then task cannot complete
        }
        return true;
    }
}
