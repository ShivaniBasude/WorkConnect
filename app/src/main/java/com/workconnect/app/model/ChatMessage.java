package com.workconnect.app.model;

import java.io.Serializable;

public class ChatMessage implements Serializable {
    private String id;
    private String jobId;
    private String senderId;
    private String senderName;
    private String senderRole; // "EMPLOYER" or "WORKER"
    private String messageText;
    private String timestamp;
    private boolean isFromMe;

    public ChatMessage() {
    }

    public ChatMessage(String id, String jobId, String senderId, String senderName, String senderRole, String messageText, String timestamp, boolean isFromMe) {
        this.id = id;
        this.jobId = jobId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.senderRole = senderRole;
        this.messageText = messageText;
        this.timestamp = timestamp;
        this.isFromMe = isFromMe;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getJobId() { return jobId; }
    public void setJobId(String jobId) { this.jobId = jobId; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSenderRole() { return senderRole; }
    public void setSenderRole(String senderRole) { this.senderRole = senderRole; }

    public String getMessageText() { return messageText; }
    public void setMessageText(String messageText) { this.messageText = messageText; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public boolean isFromMe() { return isFromMe; }
    public void setFromMe(boolean fromMe) { isFromMe = fromMe; }
}
