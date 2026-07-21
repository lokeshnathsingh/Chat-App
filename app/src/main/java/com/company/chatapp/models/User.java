package com.company.chatapp.models;

public class User {

    private String userId;
    private String userName;
    private String userEmail;
    private String imageUrl;


    public User() {
    }


    public User(
            String userId,
            String userName,
            String userEmail,
            String imageUrl
    ) {


        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
        this.imageUrl = imageUrl;
    }


    public String getUserId() {

        return userId;
    }


    public String getUserName() {

        return userName;
    }


    public String getUserEmail() {

        return userEmail;
    }


    public String getImageUrl() {

        return imageUrl;
    }
}