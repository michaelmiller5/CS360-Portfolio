package com.example.inventoryappmiller.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Shared background thread for database and password hashing work, so the
// main thread only draws the screen and never freezes on slow operations.
// A single thread keeps database writes in the order they were requested.
public final class AppExecutors {

    private static final ExecutorService DISK_IO = Executors.newSingleThreadExecutor();

    private AppExecutors() {
        // Utility class, no instances.
    }

    public static ExecutorService diskIO() {
        return DISK_IO;
    }
}
