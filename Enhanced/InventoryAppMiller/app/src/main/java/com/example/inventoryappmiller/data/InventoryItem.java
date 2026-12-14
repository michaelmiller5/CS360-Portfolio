package com.example.inventoryappmiller.data;

import java.util.Objects;

// A single inventory item: its database id, name, and quantity. Immutable,
// so a quantity change creates a new object and the list adapter can tell
// exactly which rows changed.
public final class InventoryItem {

    private final int id;
    private final String name;
    private final int quantity;

    public InventoryItem(int id, String name, int quantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    // Returns a copy of this item with a different quantity.
    public InventoryItem withQuantity(int newQuantity) {
        return new InventoryItem(id, name, newQuantity);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof InventoryItem)) {
            return false;
        }
        InventoryItem item = (InventoryItem) other;
        return id == item.id && quantity == item.quantity && Objects.equals(name, item.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, quantity);
    }
}
