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

    public LiveData<List<Label>> getLabels() {
        return repo.getLabelsLiveData();
    }

    public void logout() {
        repo.logout();
    }
}
