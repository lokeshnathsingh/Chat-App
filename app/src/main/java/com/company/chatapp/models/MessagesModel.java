package com.company.chatapp.models;

public class MessagesModel {
    String senderId,receiverId,messageId,message;

    public MessagesModel(){

    }
    public MessagesModel(String senderId, String receiverId, String messageId, String message) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.messageId = messageId;
        this.message = message;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
