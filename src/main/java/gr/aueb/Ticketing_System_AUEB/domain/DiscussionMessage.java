package gr.aueb.Ticketing_System_AUEB.domain;

import java.time.LocalDateTime;

public class DiscussionMessage
{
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
