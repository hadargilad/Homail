package com.example.myapplication.viewmodels;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.repository.LabelRepository;

public class LabelViewModelFactory
        implements ViewModelProvider.Factory {

    private final LabelRepository repo;

    public LabelViewModelFactory(LabelRepository repo) {
        this.repo = repo;
    }

    @NonNull @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(LabelViewModel.class)) {
            return (T) new LabelViewModel(repo);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
