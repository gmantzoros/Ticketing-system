package gr.aueb.ticketMicroservice.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "discussion_messages")
public class DiscussionMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) //Auto-increment for primary key
    private Integer id;

    @ManyToOne //Many Discussion Messages are associated with One ticket
    @JoinColumn(name = "ticket_id", nullable = false) //Foreign key column
    private Ticket ticket;

    //Discussion messages are associated with a user
    //Microservice stores the user id as a column in the DiscussionMessage table
    @Column(name = "user_id",nullable = true)  // This is the user id key in the DiscussionMessage table
    private Integer user_id;  // This can refer to a Customer or Engineer (since User is abstract) (Jpa now allows it to be either Customer or Engineer)

    private String content;

    @Column(name = "sent_time")
    private LocalDateTime sentTime;

    /**
     * Default constructor of DiscussionMessage
     */
    public DiscussionMessage(){}

    /**
     * Helper constructor of DiscussionMessage
     * @param content The content of the message
     * @param sentTime The date and time that the message was sent
     */
    public DiscussionMessage(String content, LocalDateTime sentTime) {
        this.content = content;
        this.sentTime = sentTime;
    }

    //Getters and setters
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSentTime() {
        return sentTime;
    }

    public void setSentTime(LocalDateTime sentTime) {
        this.sentTime = sentTime;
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

    public Integer getUser() {
        return user_id;
    }

    public void setUser(Integer user_id) {
        this.user_id = user_id;
    }
}
