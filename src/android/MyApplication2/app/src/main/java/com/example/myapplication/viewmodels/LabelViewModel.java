package com.example.myapplication.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.myapplication.models.Label;
import com.example.myapplication.repository.LabelRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for managing and filtering labels by the current user.
 */
public class LabelViewModel extends ViewModel {
    private final LabelRepository repo;

    public LabelViewModel(LabelRepository repo) {
        this.repo = repo;
    }

    /**
     * Returns LiveData observing the list of labels, filtered by the current user's ID.
     */
    public LiveData<List<Label>> getLabels() {
        return repo.getLabelsLiveData();
    }

    /**
     * Creates a new label with the given name and refreshes the labels list.
     * @param name the name of the new label
     */
    public void createLabel(String name) {
        repo.createLabel(name, result -> {
            // Trigger a reload of labels after creation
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
