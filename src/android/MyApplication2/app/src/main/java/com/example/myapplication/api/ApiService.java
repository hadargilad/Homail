package com.example.myapplication.api;

import okhttp3.ResponseBody;
import com.example.myapplication.models.Email;
import com.example.myapplication.models.UpdateUserRequest;
import com.example.myapplication.models.Label;
import com.example.myapplication.models.CreateEmailRequest;
import com.example.myapplication.models.LabelRequest;
import com.example.myapplication.models.LabelCreate;
import com.example.myapplication.models.ProfilePicBase64Request;
import com.example.myapplication.models.User;
import com.example.myapplication.models.SignupResponse;
import com.example.myapplication.models.LoginRequest;
import com.example.myapplication.models.LoginResponse;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.http.Multipart;
import retrofit2.http.PUT;
import retrofit2.http.Part;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.HTTP;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Headers;

public interface ApiService {

    @Headers("Content-Type: application/json")
    @POST("/api/tokens")
    Call<LoginResponse> loginUser(@Body LoginRequest loginRequest);

    @Multipart
    @POST("/api/users")
    Call<SignupResponse> signupUser(
            @Part("firstName") RequestBody firstName,
            @Part("lastName") RequestBody lastName,
            @Part("email") RequestBody email,
            @Part("password") RequestBody password,
            @Part("dateOfBirth") RequestBody dateOfBirth,
            @Part("gender") RequestBody gender,
            @Part("phoneNumber") RequestBody phoneNumber,
            @Part MultipartBody.Part profilePic  // שדה תמונה
    );

    @POST("/api/users/{id}/profile-pic")
    Call<ResponseBody> uploadProfileBase64(
            @Header("Authorization") String authHeader,
            @Path("id") String userId,
            @Body ProfilePicBase64Request request
    );

    @GET("api/users/{id}")
    Call<User> getUser(@Header("Authorization") String authHeader, @Path("id") String id);

    @PATCH("api/users/{id}")
    Call<ResponseBody> updateUser(
            @Header("Authorization") String authHeader,
            @Path("id") String userId,
            @Body UpdateUserRequest request
    );

    // — Emails endpoints —

    @GET("api/mails")
    Call<List<Email>> getAllMessages(@Header("Authorization") String authHeader);

    @GET("api/mails/search/{query}")
    Call<List<Email>> searchMessages(
            @Header("Authorization") String authHeader,
            @Path("query") String query
    );

    @GET("api/mails/{id}")
    Call<Email> getMessageById(
            @Header("Authorization") String authHeader,
            @Path("id") String id
    );

    @GET("api/mails/label/{labelName}")
    Call<List<Email>> getMessagesByLabel(
            @Header("Authorization") String authHeader,
            @Path("labelName") String labelName
    );


    @POST("api/mails")
    Call<ResponseBody> createMessage(
            @Header("Authorization") String authHeader,
            @Body CreateEmailRequest request
    );

    @POST("api/mails/{id}/labels")
    Call<Void> addLabelToMail(
            @Header("Authorization") String authHeader,
            @Path("id") String id,
            @Body LabelRequest labelRequest
    );

    @HTTP(method = "DELETE", path = "api/mails/{id}/labels", hasBody = true)
    Call<Void> removeLabelFromMail(
            @Header("Authorization") String authHeader,
            @Path("id") String id,
            @Body LabelRequest labelRequest
    );

    @PATCH("api/mails/{id}")
    Call<Email> editMessage(
            @Header("Authorization") String authHeader,
            @Path("id") String id,
            @Body Email updatedEmail
    );

    @DELETE("api/mails/{id}")
    Call<Void> deleteMessage(
            @Header("Authorization") String authHeader,
            @Path("id") String id
    );

    // — Labels endpoints —

    @GET("api/labels")
    Call<List<Label>> getAllLabels(@Header("Authorization") String authHeader);

    @POST("api/labels")
    Call<Label> createLabel(
            @Header("Authorization") String authHeader,
            @Body LabelCreate LabelCreate
    );

    @GET("api/labels/{id}")

    Call<Label> getLabel(@Header("Authorization") String authHeader, @Path("id") String id);

    @PATCH("api/labels/{id}")
    Call<Label> patchLabel(@Header("Authorization") String authHeader, @Path("id") String id, @Body Label label);

    @DELETE("api/labels/{id}")
    Call<Void> deleteLabel(@Header("Authorization") String authHeader, @Path("id") String id);


    @PUT("api/drafts/{id}")
    Call<Void> updateDraftRaw(@Header("Authorization") String authHeader, @Path("id") String id, @Body Map<String, Object> data);


    @PUT("/api/drafts/{id}/send")
    Call<Void> sendDraft(
            @Header("Authorization") String token,
            @Path("id") String draftId,
            @Body Map<String, Object> requestBody
    );


}
