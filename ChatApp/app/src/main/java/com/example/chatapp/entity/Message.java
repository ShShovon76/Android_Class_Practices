package com.example.chatapp.entity;

public class Message {


    public  String senderUid;

    public String recieverUid;

    public String text;

    public Message() {}

    public Message(String senderUid, String recieverUid, String text) {
        this.senderUid = senderUid;
        this.recieverUid = recieverUid;
        this.text = text;
    }
}
