package com.example.inventoryappmiller.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.inventoryappmiller.R;
import com.example.inventoryappmiller.data.InventoryRepository;
import com.example.inventoryappmiller.util.AppExecutors;
import com.example.inventoryappmiller.util.Event;
import com.example.inventoryappmiller.util.InputValidator;
import com.example.inventoryappmiller.util.ValidationResult;

// Validates and saves a new item for the Add Item screen. Only reports
// success after the database confirms the insert.
public class AddItemViewModel extends AndroidViewModel {

    private final InventoryRepository repository;

    private final MutableLiveData<Event<String>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> saved = new MutableLiveData<>();

    public AddItemViewModel(@NonNull Application application) {
        super(application);
        repository = new InventoryRepository(application);
    }

    public LiveData<Event<String>> getMessage() {
        return message;
    }

    public LiveData<Event<Boolean>> getSaved() {
        return saved;
    }

    public void addItem(String rawName, String rawQuantity) {
        ValidationResult check = InputValidator.validateItem(rawName, rawQuantity);
        if (!check.isValid()) {
            message.setValue(new Event<>(check.getErrorMessage()));
            return;
        }
        AppExecutors.diskIO().execute(() -> {
            boolean ok;
            try {
                ok = repository.addItem(check.getName(), check.getQuantity());
            } catch (RuntimeException e) {
                ok = false;
            }
            if (ok) {
                saved.postValue(new Event<>(true));
            } else {
                message.postValue(new Event<>(
                        getApplication().getString(R.string.msg_add_failed)));
            }
        });
    }
}
