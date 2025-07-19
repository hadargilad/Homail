package com.example.myapplication.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Label;
import com.example.myapplication.models.LabelRequest;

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
        api.getAllLabels(authHeader).enqueue(new Callback<List<Label>>() {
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
        api.createLabel(authHeader, new LabelRequest(name))
                .enqueue(new Callback<Label>() {
                    @Override
                    public void onResponse(Call<Label> call, Response<Label> response) {
                        boolean success = response.isSuccessful() && response.body() != null;
                        if (success) {
                            fetchLabels();
                        }
                        callback.accept(success);
                    }

                    @Override
                    public void onFailure(Call<Label> call, Throwable t) {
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
