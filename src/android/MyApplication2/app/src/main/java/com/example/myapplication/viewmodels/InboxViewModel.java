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
 * ViewModel for fetching and exposing the user’s inbox messages.
 */
public class InboxViewModel extends ViewModel {
    private final MutableLiveData<List<Email>> emails = new MutableLiveData<>();
    private final ApiService apiService = ApiClient.getApiService();

    /** Exposes the LiveData for observing in the UI */
    public LiveData<List<Email>> getEmails() {
        return emails;
    }

    /**
     * Fetches all messages for the current user.
     * @param token raw JWT token (will be prefixed with "Bearer ")
     */
    public void fetchEmails(String token) {
        apiService.getAllMessages("Bearer " + token)
                .enqueue(new Callback<List<Email>>() {
                    @Override
                    public void onResponse(Call<List<Email>> call,
                                           Response<List<Email>> response) {
                        if (response.isSuccessful()) {
                            emails.setValue(response.body());
                        } else {
                            emails.setValue(null);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Email>> call, Throwable t) {
                        emails.setValue(null);
                    }
                });
    }
}
