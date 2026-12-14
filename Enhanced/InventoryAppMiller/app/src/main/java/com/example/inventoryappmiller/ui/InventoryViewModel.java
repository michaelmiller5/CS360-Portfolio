package com.example.inventoryappmiller.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.inventoryappmiller.R;
import com.example.inventoryappmiller.data.InventoryItem;
import com.example.inventoryappmiller.data.InventoryRepository;
import com.example.inventoryappmiller.util.AppExecutors;
import com.example.inventoryappmiller.util.Event;
import com.example.inventoryappmiller.util.InputValidator;

import java.util.Collections;
import java.util.List;

// Holds the inventory list and every change made to it. The screen and the
// adapter only report button presses; all database work and business rules
// (quantity limits, the out-of-stock alert) live here.
public class InventoryViewModel extends AndroidViewModel {

    private final InventoryRepository repository;

    private final MutableLiveData<List<InventoryItem>> items =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<Event<String>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> outOfStock = new MutableLiveData<>();

    public InventoryViewModel(@NonNull Application application) {
        super(application);
        repository = new InventoryRepository(application);
    }

    public LiveData<List<InventoryItem>> getItems() {
        return items;
    }

    public LiveData<Event<String>> getMessage() {
        return message;
    }

    // Fires with an item's name when its quantity reaches zero.
    public LiveData<Event<String>> getOutOfStock() {
        return outOfStock;
    }

    // Reads the current list from the database and publishes it to the screen.
    public void loadItems() {
        AppExecutors.diskIO().execute(() -> {
            try {
                items.postValue(repository.getAllItems());
            } catch (RuntimeException e) {
                postMessage(R.string.msg_load_failed);
            }
        });
    }

    public void increaseQuantity(InventoryItem item) {
        if (item.getQuantity() >= InputValidator.MAX_QUANTITY) {
            postMessage(R.string.msg_quantity_max);
            return;
        }
        saveQuantity(item, item.getQuantity() + 1);
    }

    public void decreaseQuantity(InventoryItem item) {
        if (item.getQuantity() <= 0) {
            return;
        }
        saveQuantity(item, item.getQuantity() - 1);
    }

    public void deleteItem(InventoryItem item) {
        AppExecutors.diskIO().execute(() -> {
            try {
                if (repository.deleteItem(item.getId())) {
                    items.postValue(repository.getAllItems());
                } else {
                    postMessage(R.string.msg_delete_failed);
                }
            } catch (RuntimeException e) {
                postMessage(R.string.msg_delete_failed);
            }
        });
    }

    // Saves a new quantity, reloads the list so the screen matches the
    // database, and raises the out-of-stock alert when the item hits zero.
    private void saveQuantity(InventoryItem item, int newQuantity) {
        AppExecutors.diskIO().execute(() -> {
            try {
                if (repository.updateQuantity(item.getId(), newQuantity)) {
                    items.postValue(repository.getAllItems());
                    if (newQuantity == 0) {
                        outOfStock.postValue(new Event<>(item.getName()));
                    }
                } else {
                    postMessage(R.string.msg_update_failed);
                }
            } catch (RuntimeException e) {
                postMessage(R.string.msg_update_failed);
            }
        });
    }

    private void postMessage(int stringRes) {
        message.postValue(new Event<>(getApplication().getString(stringRes)));
    }
}
