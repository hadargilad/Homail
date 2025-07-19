package com.example.myapplication.models;

public class ProfilePicBase64Request {
    private String profilePicBase64;

    public ProfilePicBase64Request(String profilePicBase64) {
        this.profilePicBase64 = profilePicBase64;
    }

    public String getProfilePicBase64() {
        return profilePicBase64;
    }

    public void setProfilePicBase64(String profilePicBase64) {
        this.profilePicBase64 = profilePicBase64;
    }
}
