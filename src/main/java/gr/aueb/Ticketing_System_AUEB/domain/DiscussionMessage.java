package gr.aueb.Ticketing_System_AUEB.domain;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.*;

@Entity
@Table(name = "discussion_messages")
public class DiscussionMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) //Auto-increment for primary key
    private Integer id;

    @ManyToOne //Many Discussion Messages are associated with One ticket
    @JoinColumn(name = "ticket_id", nullable = false) //Foreign key column
    private Ticket ticket;

    @ManyToOne() //Many Discussion Messages are associated with One User
    @JoinColumn(name = "user_id",nullable = true)  // This is the foreign key in the DiscussionMessage table
    private User user;  // This can refer to a Customer or Engineer (since User is abstract) (Jpa now allows it to be either Customer or Engineer)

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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        DiscussionMessage that = (DiscussionMessage) o;
        return Objects.equals(getId(), that.getId()) && Objects.equals(getTicket(), that.getTicket()) && Objects.equals(getUser(), that.getUser()) && Objects.equals(getContent(), that.getContent()) && Objects.equals(getSentTime(), that.getSentTime());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getTicket(), getUser(), getContent(), getSentTime());
    }
}
