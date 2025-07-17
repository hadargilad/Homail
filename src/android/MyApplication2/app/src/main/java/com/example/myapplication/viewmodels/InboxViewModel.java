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

public class InboxViewModel extends ViewModel {
    private final MutableLiveData<List<Email>> emails = new MutableLiveData<>();
    private final ApiService apiService = ApiClient.getApiService();

    public LiveData<List<Email>> getEmails() {
        return emails;
    }

    public void fetchEmails(String token) {
        apiService.getAllMessages("Bearer " + token).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<Email>> call, Response<List<Email>> response) {
                if (response.isSuccessful()) {
                    emails.setValue(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Email>> call, Throwable t) {
                emails.setValue(null);
            }
        });
    }
}

