package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) //Auto-increment for primary key
    private Integer id;

    @ManyToOne // Many tickets are associated with one customer
    @JoinColumn(name = "customer_id", nullable = false) // Maps the foreign key column
    private Customer customer;

    @ManyToOne // Many tickets are associated with one engineer
    @JoinColumn(name = "engineer_id", nullable = true) // Maps the foreign key column
    private Engineer engineer;

    @ManyToOne // Many tickets can be linked to one software system
    @JoinColumn(name = "software_system_id", nullable = true) // Maps the foreign key column "software_system_id"
    private SoftwareSystem softwareSystem;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true , fetch = FetchType.EAGER) //One Ticket can have many Tasks
    //The mappedBy attribute specifies that the tasks field is mapped by the ticket field in the Task class.
    //cascade = CascadeType.ALL ensures that tasks are persisted, updated, or deleted along with the ticket.
    //orphanRemoval = true ensures that removing a task from the Ticket's set will also delete it from the database.
    private Set<Task> tasks = new HashSet<>();

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    //The mappedBy attribute specifies that the message field is mapped by the ticket field in the DiscussionMessage class.
    //cascade = CascadeType.ALL ensures that messages are persisted, updated, or deleted along with the ticket.
    //orphanRemoval = true ensures that removing a message from the Ticket's set will also delete it from the database.
    private Set<DiscussionMessage> discussionMessages = new HashSet<>();

    @Column(name = "created_time", nullable = false) // Maps the "created_time" column, not null
    private LocalDateTime createdTime;

    @Column(name = "closed_time") // Maps the "closed_time" column
    private LocalDateTime closedTime;

    @Column(name = "description", nullable = false) // Maps the "description" column, not null
    private String description;

    @Column(name = "is_open", nullable = false) // Maps the "is_open" column, not null
    private Boolean isOpen;

    @Column(name = "review_score") // Maps the "review_score" column
    private Integer reviewScore;

    /**
     * Default constructor of Ticket
     */
    public Ticket (){

    }

    /**
     * Helper constructor of Ticket
     * @param createdTime Time and Date when the ticket was created
     * @param closedTime Time and Date when the ticket was closed
     * @param description Ticket's Description
     * @param isOpen Checks if the ticket is open
     * @param reviewScore Customer's review that goes to the Engineer
     */
    public Ticket(LocalDateTime createdTime, LocalDateTime closedTime, String description, Boolean isOpen, Integer reviewScore) {

        setCreatedTime(createdTime); // Use setter to enforce created time validation
        setClosedTime(closedTime);  // Use setter to enforce closed time validation
        setDescription(description); // Use setter to enforce description validation
        setOpen(isOpen);            // Use setter for validation
        setReviewScore(reviewScore); //Using Setter to enforce review score validation
    }

    //Getters and Setters
    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        if (createdTime == null) {
            throw new IllegalArgumentException("Created time cannot be null");
        }
        this.createdTime = createdTime;
    }

    public LocalDateTime getClosedTime() {
        return closedTime;
    }

    public void setClosedTime(LocalDateTime closedTime) {
        if (getClosedTime() != null) {
            throw new IllegalArgumentException("Closed time has already been set");
        }
        if (createdTime == null) {
            throw new IllegalArgumentException("Closed time must be set after created time");
        }
        if (closedTime != null && closedTime.isBefore(createdTime)) {
            throw new IllegalArgumentException("Closed time value  must be chronologically after created time");
        }
        this.closedTime = closedTime;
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

    public Boolean getOpen() {
        return isOpen;
    }

    public void setOpen(Boolean open) {
        if (open == Boolean.FALSE && closedTime == null) {
            throw new IllegalArgumentException("Closed time cannot be null when the ticket is closed (isOpen is false)");
        }
        isOpen = open;
    }

    public Integer getReviewScore() {
        return reviewScore;
    }

    public void setReviewScore(Integer reviewScore) {
        if (reviewScore != null && (reviewScore < 0 || reviewScore > 10)) {
            throw new IllegalArgumentException("Review score must be between 0 and 10");
        }
        this.reviewScore = reviewScore;
    }

    public Integer getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Engineer getEngineer() {
        return engineer;
    }

    public void setEngineer(Engineer engineer) {
        this.engineer = engineer;
    }

    public SoftwareSystem getSoftwareSystem() {
        return softwareSystem;
    }

    public void setSoftwareSystem(SoftwareSystem softwareSystem) {
        this.softwareSystem = softwareSystem;
    }

    public Set<Task> getTasks() {
        return tasks;
    }

    public void setTasks(Set<Task> tasks) {
        this.tasks = tasks;
    }

    public Set<DiscussionMessage> getDiscussionMessages() {
        return discussionMessages;
    }

    public void setDiscussionMessages(Set<DiscussionMessage> discussionMessages) {
        for (DiscussionMessage message : discussionMessages) {
            message.setTicket(this);  // Ensure that each message is associated with this ticket
        }
        this.discussionMessages = discussionMessages;
    }

    // Equals and hash code
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Ticket ticket = (Ticket) o;
        return Objects.equals(getId(), ticket.getId()) && Objects.equals(getCustomer(), ticket.getCustomer()) && Objects.equals(getSoftwareSystem(), ticket.getSoftwareSystem()) && Objects.equals(getDescription(), ticket.getDescription());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getCustomer(), getSoftwareSystem(), getDescription());
    }

    // Additional domain functionality

    /**
     * Adds a task to the prerequisites
     * @param dm The task to be added
     */
    public void addDiscussionMessage(DiscussionMessage dm){
        if(dm==null) throw new IllegalArgumentException("Discussion message cannot be null");
        discussionMessages.add(dm); //it will not be added if it already exists
    }

    /**
     * Removes a task from the prerequisites
     * @param dm The task to be added
     */
    public void removeDiscussionMessage(DiscussionMessage dm){
        if(dm==null) throw new IllegalArgumentException("Discussion message cannot be null");
        if(discussionMessages.isEmpty()) return;
        discussionMessages.remove(dm);
    }

    /**
     * Evaluates whether the ticket can be closed based on its tasks
     * @return true if all the required tasks have been completed
     */
    public boolean canCloseTicket(){
        // Retrieve tasks
        if(tasks ==  null) return false;

        if (tasks.isEmpty()) {
            return false; // Cannot close ticket if it has 0 tasks
        }

        if(!isOpen) return false; // Cannot close ticket if it is already closed

        //check if all tasks are completed
        for (Task task : tasks) {
            if (task == null || !task.getCompleted()) {
                return false; // Return false if a task is null or not completed
            }
        }
        return true;
    }
}
