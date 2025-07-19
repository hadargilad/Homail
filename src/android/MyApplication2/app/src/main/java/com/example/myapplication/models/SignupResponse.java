package com.example.myapplication.models;

import com.google.gson.annotations.SerializedName;

public class SignupResponse {
    @SerializedName("token")
    private String token;

    public String getToken() {
        return token;
    }
}
