package gr.aueb.Ticketing_System_AUEB.domain;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "discussion_messages")
public class DiscussionMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) //Auto-increment for primary key
    private Integer id;

    @ManyToOne //Many Discussion Messages are associated with One ticket
    @JoinColumn(name = "ticket_id") //Foreign key column
    private Ticket ticket;

    @OneToOne //One Discussion Message is associated with One User
    @JoinColumn(name = "user_id")  // This is the foreign key in the DiscussionMessage table
    private User user;  // This can refer to a Customer or Engineer (since User is abstract) (Jpa now allows it to be either Customer or Engineer)

    private String content;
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

    // Additional checks: content should not be an empty string, sentdate should have a minimum e.g. after 2020
}
