package com.example.pathwaypalapp;
public class ChatMessage {
    public static final int USER_MESSAGE = 1;
    public static final int BOT_MESSAGE = 2;

    private String message;
    private int type; // Represents whether the message is from the user or the bot

    public ChatMessage(String message, int type) {
        this.message = message;
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public int getType() {
        return type;
    }
}
