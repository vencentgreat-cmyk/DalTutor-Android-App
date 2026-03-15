package com.example.daltutor.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.daltutor.model.Tutorial;
import com.example.daltutor.data.TutorialRepository;
import com.example.daltutor.core.TutorialSearchFilter;

import java.util.List;

/**
 * ViewModel owned by SearchActivity/Fragment.
 * Exposes LiveData so the UI can observe filtered/sorted results.
 */
public class TutorialSearchViewModel extends ViewModel {

    private final TutorialRepository repository;
    private final TutorialSearchFilter filter;

    private final MutableLiveData<List<Tutorial>> tutorialsLiveData = new MutableLiveData<>();
    private final MutableLiveData<String>         errorLiveData     = new MutableLiveData<>();

    /**
     * @param repository the data source used to fetch tutorials from Firebase
     * @param filter the filter/sort utility applied to tutorial lists
     */
    public TutorialSearchViewModel(TutorialRepository repository, TutorialSearchFilter filter) {
        this.repository = repository;
        this.filter     = filter;
    }

    /**
     * @return LiveData emitting the current filtered or sorted list of tutorials
     */
    public LiveData<List<Tutorial>> getTutorials() { return tutorialsLiveData; }

    /**
     * @return LiveData emitting an error message if a repository operation fails
     */
    public LiveData<String> getError() { return errorLiveData; }

    /**
     * Fetches all tutorials from Firebase and posts the result to tutorialsLiveData.
     * Posts to errorLiveData on failure.
     */
    public void loadTutorials() {
        repository.fetchAllTutorials(new TutorialRepository.TutorialCallback() {
            @Override public void onSuccess(List<Tutorial> tutorials) {
                tutorialsLiveData.setValue(tutorials);
            }
            @Override public void onFailure(Exception e) {
                errorLiveData.setValue(e.getMessage());
            }
        });
    }

    /**
     * Filters the given list by subject code and numeric code and posts the result to tutorialsLiveData.
     *
     * @param all the full list of tutorials to filter
     * @param subjectCode the subject code to match (e.g. "CSCI")
     * @param numericCode the numeric code to match (e.g. "2110")
     */
    public void searchByCourseCode(List<Tutorial> all, String subjectCode, String numericCode) {
        tutorialsLiveData.setValue(
                filter.filterByCourseCode(all, subjectCode, numericCode));
    }

    /**
     * Filters the given list by a keyword match against subject matter and posts the result to tutorialsLiveData.
     *
     * @param all the full list of tutorials to filter
     * @param keyword the keyword to search for
     */
    public void searchBySubjectMatter(List<Tutorial> all, String keyword) {
        tutorialsLiveData.setValue(filter.filterBySubjectMatter(all, keyword));
    }

    /**
     * Sorts the given list by date/time ascending and posts the result to tutorialsLiveData.
     *
     * @param all the full list of tutorials to sort
     */
    public void sortByDateTime(List<Tutorial> all) {
        tutorialsLiveData.setValue(filter.sortByDateTime(all));
    }

    /**
     * Sorts the given list by distance from the reference coordinates and posts the result to tutorialsLiveData.
     *
     * @param all the full list of tutorials to sort
     * @param refLat the reference latitude to measure distance from
     * @param refLng the reference longitude to measure distance from
     */
    public void sortByDistance(List<Tutorial> all, double refLat, double refLng) {
        tutorialsLiveData.setValue(filter.sortByDistance(all, refLat, refLng));
    }
}