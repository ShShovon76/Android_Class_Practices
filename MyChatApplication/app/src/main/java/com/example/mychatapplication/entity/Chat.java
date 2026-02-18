package com.example.mychatapplication.entity;

import java.util.List;

public class Chat {
    public String chatId;
    public List<String> participants;
    public String lastMessage;
    public long lastMessageTime;

    public Chat() {
    }

    public Chat(List<String> participants, String lastMessage, long lastMessageTime) {
        this.participants = participants;
        this.lastMessage = lastMessage;
        this.lastMessageTime = lastMessageTime;
    }
}
