package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

public class Ticket {

    private LocalDateTime createdTime;
    private LocalDateTime closedTime;
    private String description;
    private Boolean isOpen;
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
        if (closedTime != null && createdTime != null && closedTime.isBefore(createdTime)) {
            throw new IllegalArgumentException("Closed time must be after created time");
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
}
