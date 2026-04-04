package com.example.daltutor.ui;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.daltutor.core.TutorialSearchFilter;
import com.example.daltutor.data.TutorialRepository;

/**
 * Factory for creating TutorialSearchViewModel with constructor arguments.
 * Required because TutorialSearchViewModel takes a non-default constructor.
 */
public class TutorialSearchViewModelFactory implements ViewModelProvider.Factory {

    private final TutorialRepository repository;
    private final TutorialSearchFilter filter;

    /**
     * @param repository the data source for tutorial fetching
     * @param filter the filter/sort logic to inject into the ViewModel
     */
    public TutorialSearchViewModelFactory(TutorialRepository repository, TutorialSearchFilter filter) {
        this.repository = repository;
        this.filter     = filter;
    }

    /**
     * @param modelClass the ViewModel class to instantiate
     * @return a new TutorialSearchViewModel instance
     */
    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new TutorialSearchViewModel(repository, filter);
    }
}