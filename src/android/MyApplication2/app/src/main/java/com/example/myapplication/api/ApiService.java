package com.example.myapplication.api;

import com.example.myapplication.LoginRequest;
import com.example.myapplication.LoginResponse;
import com.example.myapplication.models.Email;
import com.example.myapplication.models.Label;
import com.example.myapplication.models.LabelRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.HTTP;
import retrofit2.http.POST;
import retrofit2.http.PATCH;
import retrofit2.http.DELETE;
import retrofit2.http.Headers;
import retrofit2.http.Path;

public interface ApiService {

    @Headers("Content-Type: application/json")
    @POST("/api/tokens")
    Call<LoginResponse> loginUser(@Body LoginRequest loginRequest);

    @GET("api/mails")
    Call<List<Email>> getAllMessages(@Header("Authorization") String authHeader);

    @GET("api/mails/search/{query}")
    Call<List<Email>> searchMessages(@Header("Authorization") String authHeader, @Path("query") String query);

    @GET("api/mails/{id}")
    Call<Email> getMessageById(@Header("Authorization") String authHeader, @Path("id") String id);

    @GET("api/mails/label/{labelName}")
    Call<List<Email>> getMessagesByLabel(@Header("Authorization") String authHeader, @Path("labelName") String labelName);

    @POST("api/mails")
    Call<Email> createMessage(@Header("Authorization") String authHeader, @Body Email newEmail);

    @POST("api/mails/{id}/labels")
    Call<Void> addLabel(@Header("Authorization") String authHeader, @Path("id") String id, @Body LabelRequest labelRequest);

    @HTTP(method = "DELETE", path = "api/mails/{id}/labels", hasBody = true)
    Call<Void> removeLabel(@Header("Authorization") String authHeader, @Path("id") String id, @Body LabelRequest labelRequest);

    @PATCH("api/mails/{id}")
    Call<Email> editMessage(@Header("Authorization") String authHeader, @Path("id") String id, @Body Email updatedEmail);

    @DELETE("api/mails/{id}")
    Call<Void> deleteMessage(@Header("Authorization") String authHeader, @Path("id") String id);

    @GET("api/labels")
    Call<List<Label>> getAllLabels(@Header("Authorization") String authHeader);

    @POST("api/labels")
    Call<Label> createLabel(@Header("Authorization") String authHeader, @Body Label label);

    @GET("api/labels/{id}")
    Call<Label> getLabel(@Header("Authorization") String authHeader, @Path("id") int id);

    @PATCH("api/labels/{id}")
    Call<Label> patchLabel(@Header("Authorization") String authHeader, @Path("id") int id, @Body Label label);

    @DELETE("api/labels/{id}")
    Call<Void> deleteLabel(@Header("Authorization") String authHeader, @Path("id") int id);
}
