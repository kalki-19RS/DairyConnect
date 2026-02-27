package com.example.dairyconnect;

import com.google.firebase.firestore.Exclude;

public class MessageModel {

    private String id;
    private String sender;      // "admin" or "customer"
    private String text;
    private long timestamp;
    private boolean isDeleted;
    private String type;

    /*
     * STATUS
     * 0 = SENT   ✔
     * 2 = SEEN   ✓✓ blue
     */
    private Integer status;

    public MessageModel() {
    }

    public MessageModel(String sender, String text, long timestamp, String type) {
        this.sender = sender;
        this.text = text;
        this.timestamp = timestamp;
        this.type = type;
        this.isDeleted = false;
        this.status = 0; // SENT
    }

    @Exclude
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getStatus() {
        return status == null ? 0 : status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getSender() {
        return sender;
    }

    public String getText() {
        return text;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public String getType() {
        return type;
    }
}
