package com.example.myapplication.repository;

import android.content.SharedPreferences;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Label;
import com.example.myapplication.models.LabelCreate;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LabelRepository {
    private final ApiService api;
    private final SharedPreferences prefs;
    private final MutableLiveData<List<Label>> labels = new MutableLiveData<>();

    public LabelRepository(ApiService api, SharedPreferences prefs) {
        this.api = api;
        this.prefs = prefs;
    }

    private String getAuthHeader() {
        String token = prefs.getString("jwt_token", "");
        return "Bearer " + token;
    }

    private void fetchLabels() {
        String header = getAuthHeader();
        Log.d("LabelRepo", "Fetching labels with JWT: " + header);
        api.getAllLabels(header).enqueue(new Callback<List<Label>>() {
            @Override
            public void onResponse(Call<List<Label>> call, Response<List<Label>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Label> fetched = response.body();
                    Log.d("LabelRepo", "RAW labels payload: " + new Gson().toJson(fetched));
                    labels.postValue(fetched);
                } else {
                    Log.e("LabelRepo", "Failed to fetch labels, HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Label>> call, Throwable t) {
                Log.e("LabelRepo", "Network error fetching labels", t);
            }
        });
    }

    /**
     * Exposes LiveData of current labels, triggers a refresh.
     */
    public LiveData<List<Label>> getLabelsLiveData() {
        fetchLabels();
        return labels;
    }

    /**
     * Creates a new label via the API and invokes the callback with the result status.
     * After a successful creation, refreshes the labels list.
     */
    public void createLabel(String name, Consumer<Boolean> callback) {
        String header = getAuthHeader();
        api.createLabel(header, new LabelCreate(name))
                .enqueue(new Callback<Label>() {
                    @Override
                    public void onResponse(Call<Label> call, Response<Label> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Label label = response.body();
                            Log.d("LabelRepo", "Label created: " + new Gson().toJson(label));
                            fetchLabels();
                            callback.accept(true);
                        } else {
                            try {
                                String err = response.errorBody() != null ? response.errorBody().string() : "";
                                Log.e("LabelRepo", "Create failed HTTP " + response.code() + ", " + err);
                            } catch (IOException e) {
                                Log.e("LabelRepo", "Error reading error body", e);
                            }
                            callback.accept(false);
                        }
                    }

                    @Override
                    public void onFailure(Call<Label> call, Throwable t) {
                        Log.e("LabelRepo", "Network error creating label", t);
                        callback.accept(false);
                    }
                });
    }

    /**
     * Trigger a reload of labels from the server.
     */
    public void reloadLabels() {
        fetchLabels();
    }

    /**
     * Logs out the user and clears any persistent data.
     */
    public void logout() {
        prefs.edit().remove("jwt_token").apply();
        labels.postValue(null);
    }
}
