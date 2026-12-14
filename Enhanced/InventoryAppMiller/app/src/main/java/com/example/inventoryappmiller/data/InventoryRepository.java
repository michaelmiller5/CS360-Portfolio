package com.example.inventoryappmiller.data;

import android.content.Context;

import java.util.List;

// The only class that reads or writes inventory data. The ViewModels call
// this instead of the database, so the storage could change later without
// touching any screen. Callers run these methods off the main thread.
public class InventoryRepository {

    private final DatabaseHelper db;

    public InventoryRepository(Context context) {
        this.db = DatabaseHelper.getInstance(context);
    }

    public List<InventoryItem> getAllItems() {
        return db.getAllItems();
    }

    // Returns true if the item was saved.
    public boolean addItem(String name, int quantity) {
        return db.insertItem(name, quantity) != -1;
    }

    // Returns true if the quantity was saved.
    public boolean updateQuantity(int id, int quantity) {
        return db.updateQuantity(id, quantity);
    }

    // Returns true if the item was deleted.
    public boolean deleteItem(int id) {
        return db.deleteItem(id);
    }
}
