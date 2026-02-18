package com.example.mychatapplication.entity;

public class Message {
    public String messageId;
    public String senderId;
    public String receiverId;
    public String text;
    public long timestamp;
    public boolean isSeen;

    public Message() {
    }

    public Message(String senderId, String receiverId, String text, long timestamp) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.text = text;
        this.timestamp = timestamp;
    }

    public Message(String senderId, String receiverId, String text, long timestamp, boolean isSeen) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.text = text;
        this.timestamp = timestamp;
        this.isSeen = isSeen;
    }
}
