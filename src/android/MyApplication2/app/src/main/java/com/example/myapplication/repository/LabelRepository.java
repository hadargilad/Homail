package com.example.myapplication.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Label;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LabelRepository {
    private final ApiService api;
    private final String authHeader;
    private final MutableLiveData<List<Label>> labels = new MutableLiveData<>();

    public LabelRepository(ApiService api, String authHeader) {
        this.api = api;
        this.authHeader = authHeader;
        fetchLabels();
    }

    private void fetchLabels() {
        api.getAllLabels(authHeader).enqueue(new Callback<List<Label>>() {
            @Override public void onResponse(Call<List<Label>> c, Response<List<Label>> r) {
                if (r.isSuccessful()) {
                    labels.postValue(r.body());
                }
            }
            @Override public void onFailure(Call<List<Label>> c, Throwable t) { }
        });
    }

    public LiveData<List<Label>> getLabelsLiveData() {
        return labels;
    }

    public void logout() {
        // e.g. clear token in prefs
    }
}
