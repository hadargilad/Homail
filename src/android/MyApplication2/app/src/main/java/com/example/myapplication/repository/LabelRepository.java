package com.example.myapplication.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import android.util.Log;
import com.google.gson.Gson;

import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Label;
import com.example.myapplication.models.LabelCreate;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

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
        api.getAllLabels(authHeader).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<Label>> call, Response<List<Label>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    labels.postValue(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Label>> call, Throwable t) {
                // Optionally handle failure
            }
        });
    }

    /**
     * Exposes LiveData of current labels.
     */
    public LiveData<List<Label>> getLabelsLiveData() {
        return labels;
    }

    /**
     * Creates a new label via the API and invokes the callback with the result status.
     * After a successful creation, refreshes the labels list.
     * @param name the label name to create
     * @param callback consumer accepting 'true' if creation succeeded, 'false' otherwise
     */
    public void createLabel(String name, Consumer<Boolean> callback) {
        api.createLabel(authHeader, new LabelCreate(name))
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<Label> call, Response<Label> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Label label = response.body();
                            Log.d("LabelRepo", "Label created successfully: " + new Gson().toJson(label));
                            fetchLabels();
                            callback.accept(true);
                        } else {
                            try {
                                String errorJson = response.errorBody() != null ? response.errorBody().string() : "null";
                                Log.e("LabelRepo", "Create label failed. Code: " + response.code() + ", Error body: " + errorJson);
                            } catch (IOException e) {
                                Log.e("LabelRepo", "Error reading errorBody", e);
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
     * Triggers a reload of labels from the server.
     */
    public void reloadLabels() {
        fetchLabels();
    }

    /**
     * Logs out the user and clears any persistent data.
     */
    public void logout() {
        // e.g. clear token in prefs
    }
}
