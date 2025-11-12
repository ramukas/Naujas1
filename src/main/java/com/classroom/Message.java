package com.classroom;

import com.google.gson.Gson;

/**
 * Pranešimo klasė tinklo komunikacijai
 */
public class Message {
    public enum Type {
        CONNECT,           // Prisijungimas
        DISCONNECT,        // Atsijungimas
        SCREEN_UPDATE,     // Ekrano atnaujinimas
        URL_CHANGE,        // URL pakeitimas
        STUDENT_LIST,      // Mokinių sąrašas
        REQUEST_SCREEN,    // Prašymas ekrano
        DRAWING_DATA,      // Piešimo duomenys
        CONTROL_COMMAND    // Valdymo komanda
    }

    private Type type;
    private String senderId;
    private String recipientId;
    private String data;
    private long timestamp;

    public Message() {
        this.timestamp = System.currentTimeMillis();
    }

    public Message(Type type, String senderId, String data) {
        this.type = type;
        this.senderId = senderId;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    public Message(Type type, String senderId, String recipientId, String data) {
        this.type = type;
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String toJson() {
        return new Gson().toJson(this);
    }

    public static Message fromJson(String json) {
        return new Gson().fromJson(json, Message.class);
    }
}
