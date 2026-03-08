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

    private final MutableLiveData<List<Tutorial>> tutorialsLiveData  = new MutableLiveData<>();
    private final MutableLiveData<String>         errorLiveData      = new MutableLiveData<>();

    public TutorialSearchViewModel(TutorialRepository repository, TutorialSearchFilter filter) {
        this.repository = repository;
        this.filter     = filter;
    }

    public LiveData<List<Tutorial>> getTutorials() { return tutorialsLiveData; }
    public LiveData<String>         getError()     { return errorLiveData; }

    /** AC1 – Triggers a Firebase read; result lands in tutorialsLiveData. */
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

    /** AC2 */
    public void searchByCourseCode(List<Tutorial> all,
                                   String subjectCode, String numericCode) {
        tutorialsLiveData.setValue(
                filter.filterByCourseCode(all, subjectCode, numericCode));
    }

    /** AC3 */
    public void searchBySubjectMatter(List<Tutorial> all, String keyword) {
        tutorialsLiveData.setValue(filter.filterBySubjectMatter(all, keyword));
    }

    /** AC4 */
    public void sortByDateTime(List<Tutorial> all) {
        tutorialsLiveData.setValue(filter.sortByDateTime(all));
    }

    /** AC5 */
    public void sortByDistance(List<Tutorial> all, double refLat, double refLng) {
        tutorialsLiveData.setValue(filter.sortByDistance(all, refLat, refLng));
    }
}