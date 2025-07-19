package com.example.myapplication.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Email;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * ViewModel for fetching and exposing the user’s inbox messages, optionally filtered by label.
 */
public class InboxViewModel extends ViewModel {
    private final MutableLiveData<List<Email>> emailsLiveData = new MutableLiveData<>();
    private final ApiService apiService = ApiClient.getApiService();

    /**
     * Exposes the LiveData for observing in the UI.
     */
    public LiveData<List<Email>> getEmails() {
        return emailsLiveData;
    }

    /**
     * Fetches all messages for the current user.
     * @param token raw JWT token (will be prefixed with "Bearer ")
     */
    public void fetchEmails(String token) {
        String authHeader = "Bearer " + token;
        apiService.getAllMessages(authHeader)
                .enqueue(new Callback<List<Email>>() {
                    @Override
                    public void onResponse(Call<List<Email>> call, Response<List<Email>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            emailsLiveData.setValue(response.body());
                        } else {
                            emailsLiveData.setValue(null);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Email>> call, Throwable t) {
                        emailsLiveData.setValue(null);
                    }
                });
    }

    /**
     * Fetches all messages for a specific label.
     * @param token   raw JWT token (will be prefixed with "Bearer ")
     * @param labelId MongoDB label ID to filter messages
     */
    public void fetchEmailsByLabel(String token, String labelId) {
        String authHeader = "Bearer " + token;
        apiService.getMessagesByLabel(authHeader, labelId)
                .enqueue(new Callback<List<Email>>() {
                    @Override
                    public void onResponse(Call<List<Email>> call, Response<List<Email>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            emailsLiveData.setValue(response.body());
                        } else {
                            emailsLiveData.setValue(null);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Email>> call, Throwable t) {
                        emailsLiveData.setValue(null);
                    }
                });
    }
}
