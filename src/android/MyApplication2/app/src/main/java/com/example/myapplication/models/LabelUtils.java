package com.example.myapplication.models;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Email;
import com.example.myapplication.models.Label;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LabelUtils {

    /**
     * Callback interface for returning label ID result asynchronously.
     */
    public interface LabelIdCallback {
        void onResult(String labelId);
    }

    public interface EmailCallback {
        void onResult(List<String> emails);
    }


    /**
     * Asynchronously fetches the label ID by label name for the authenticated user via API.
     *
     * @param token     JWT auth token
     * @param labelName name of the label to search (e.g., "Drafts")
     * @param callback  callback to receive the label ID or null
     */
    public static void getLabelIdByUserAndName(String token, String labelName, LabelIdCallback callback) {
        if (token == null || labelName == null || callback == null) {
            callback.onResult(null);
            return;
        }

        ApiService apiService = ApiClient.getApiService();
        String authHeader = "Bearer " + token;

        apiService.getAllLabels(authHeader).enqueue(new Callback<List<Label>>() {
            @Override
            public void onResponse(Call<List<Label>> call, Response<List<Label>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Label label : response.body()) {
                        if (labelName.equalsIgnoreCase(label.getName())) {
                            callback.onResult(label.getId());
                            return;
                        }
                    }
                    callback.onResult(null); // Label not found
                } else {
                    callback.onResult(null);
                }
            }

            @Override
            public void onFailure(Call<List<Label>> call, Throwable t) {
                callback.onResult(null);
            }
        });
    }

    /**
     * Checks if the given email has a specific label for the given user.
     *
     * @param email   the email to check
     * @param userId  the user ID
     * @param labelId the label ID to search for
     * @return true if the label is assigned to this user for this email
     */
    public static boolean hasLabel(Email email, String userId, String labelId) {
        if (email == null || userId == null || labelId == null) return false;

        Map<String, List<String>> labels = email.getLabels();
        return labels != null &&
                labels.containsKey(userId) &&
                labels.get(userId).contains(labelId);
    }


    public static void fetchEmailsByUserIds(Context context, List<String> userIds, EmailCallback callback) {
        if (userIds == null || userIds.isEmpty() || context == null) {
            callback.onResult(Collections.emptyList());
            return;
        }

        SharedPreferences prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE);
        String token = prefs.getString("jwt_token", null);
        if (token == null) {
            callback.onResult(Collections.emptyList());
            return;
        }

        ApiService api = ApiClient.getApiService();
        List<String> emails = new ArrayList<>();

        final int[] remaining = {userIds.size()};
        for (String id : userIds) {
            api.getUser("Bearer " + token, id).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        emails.add(response.body().getEmail());
                    }
                    checkDone();
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    checkDone();
                }

                private void checkDone() {
                    remaining[0]--;
                    if (remaining[0] == 0) {
                        callback.onResult(emails);
                    }
                }
            });
        }
    }

}
