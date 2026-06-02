package com.example.sit708_81c;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "messages",
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "userId",
                childColumns = "userId",
                onDelete = ForeignKey.CASCADE
        )
)
public class Message {
    @PrimaryKey(autoGenerate = true)
    private int messageId;

    private int userId;
    private String sender;
    private String content;
    private String timestamp;

    public Message(int userId, String sender, String content, String timestamp) {
        this.userId = userId;
        this.sender = sender;
        this.content = content;
        this.timestamp = timestamp;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public int getUserId() {
        return userId;
    }

    public String getSender() {
        return sender;
    }

    public String getContent() {
        return content;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public boolean isFromUser() {
        return "USER".equals(sender);
    }
}
