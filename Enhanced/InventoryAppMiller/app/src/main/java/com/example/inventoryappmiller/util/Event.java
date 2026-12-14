package com.example.inventoryappmiller.util;

// Wraps a one-time value sent from a ViewModel to a screen, such as a toast
// message. Once handled it is not delivered again, so messages do not repeat
// when the screen is rotated and observers are attached again.
public final class Event<T> {

    private final T content;
    private boolean handled = false;

    public Event(T content) {
        this.content = content;
    }

    // Returns the content the first time it is called, then null after that.
    public T getContentIfNotHandled() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }
}
