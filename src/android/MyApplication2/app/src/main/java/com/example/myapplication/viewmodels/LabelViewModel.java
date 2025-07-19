package com.example.myapplication.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.myapplication.models.Label;
import com.example.myapplication.repository.LabelRepository;

import java.util.List;

public class LabelViewModel extends ViewModel {
    private final LabelRepository repo;

    public LabelViewModel(LabelRepository repo) {
        this.repo = repo;
    }

    /**
     * Returns LiveData observing the list of labels.
     */
    public LiveData<List<Label>> getLabels() {
        return repo.getLabelsLiveData();
    }

    /**
     * Creates a new label with the given name and refreshes the labels list.
     * @param name the name of the new label
     */
    public void createLabel(String name) {
        // Delegate to the repository to create the label in the backend/database
        repo.createLabel(name, result -> {
            // On success or failure, you can refresh the labels or handle errors
            // Here we simply trigger a reload of labels from the repository
            repo.reloadLabels();
        });
    }

    /**
     * Logs the user out and clears any user-specific data.
     */
    public void logout() {
        repo.logout();
    }
}
