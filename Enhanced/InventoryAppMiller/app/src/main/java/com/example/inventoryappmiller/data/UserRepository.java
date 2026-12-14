package com.example.inventoryappmiller.data;

import android.content.Context;

import com.example.inventoryappmiller.security.PasswordHasher;

// The only class that reads or writes user accounts. Handles hashing new
// passwords and verifying logins, so no other class ever sees a stored hash.
// Methods do database and hashing work, so callers run them off the main thread.
public class UserRepository {

    // Outcome of an account creation attempt.
    public enum RegisterResult { SUCCESS, USERNAME_TAKEN, FAILED }

    private final DatabaseHelper db;

    public UserRepository(Context context) {
        this.db = DatabaseHelper.getInstance(context);
    }

    // Creates an account with a new random salt and a hashed password.
    public RegisterResult register(String username, String password) {
        if (db.userExists(username)) {
            return RegisterResult.USERNAME_TAKEN;
        }
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash(password, salt);
        return db.insertUser(username, hash, salt) ? RegisterResult.SUCCESS : RegisterResult.FAILED;
    }

    // Returns true only if the user exists and the password matches its hash.
    public boolean login(String username, String password) {
        DatabaseHelper.StoredCredentials stored = db.getCredentials(username);
        if (stored == null) {
            return false;
        }
        return PasswordHasher.verify(password, stored.salt, stored.passwordHash);
    }
}
