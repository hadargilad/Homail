package com.example.myapplication.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.myapplication.models.Label;
import com.example.myapplication.repository.LabelRepository;

import java.util.List;

/**
 * ViewModel for managing labels and delegating operations to the repository.
 */
public class LabelViewModel extends ViewModel {
    private final LabelRepository repo;

    public LabelViewModel(LabelRepository repo) {
        this.repo = repo;
    }

    /**
     * Returns LiveData observing the list of labels for current user.
     */
    public LiveData<List<Label>> getLabels() {
        return repo.getLabelsLiveData();
    }

    /**
     * Triggers a reload of labels from the server.
     */
    public void reloadLabels() {
        repo.reloadLabels();
    }

    /**
     * Creates a new label with the given name and refreshes the labels list.
     * @param name the name of the new label
     */
    public void createLabel(String name) {
        repo.createLabel(name, result -> repo.reloadLabels());
    }

    /**
     * Logs the user out and clears any user-specific data.
     */
    public void logout() {
        repo.logout();
    }
}
