package com.example.inventoryappmiller.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.inventoryappmiller.security.PasswordHasher;

import java.util.ArrayList;
import java.util.List;

// DatabaseHelper manages the SQLite database for the inventory app. It holds
// two tables: users (with salted password hashes) and inventory items.
// Only the repositories call this class; the screens never touch it directly.
public class DatabaseHelper extends SQLiteOpenHelper {

    // Database file name and version. Version 2 replaced plain text passwords
    // with a salted hash and a per-user salt.
    private static final String DATABASE_NAME = "inventory.db";
    private static final int DATABASE_VERSION = 2;

    // Users table and its columns.
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "_id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD_HASH = "password_hash";
    private static final String COL_SALT = "salt";

    // Column that held plain text passwords in version 1, read only during migration.
    private static final String COL_LEGACY_PASSWORD = "password";

    // Inventory table and its columns.
    private static final String TABLE_INVENTORY = "inventory";
    private static final String COL_ITEM_ID = "_id";
    private static final String COL_ITEM_NAME = "name";
    private static final String COL_ITEM_QTY = "quantity";

    private static volatile DatabaseHelper instance;

    // One shared helper for the whole app instead of one per screen.
    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (DatabaseHelper.class) {
                if (instance == null) {
                    instance = new DatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create both tables when the database is first set up.
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(createUsersTableSql(TABLE_USERS));
        db.execSQL("CREATE TABLE " + TABLE_INVENTORY + " (" +
                COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ITEM_NAME + " TEXT NOT NULL, " +
                COL_ITEM_QTY + " INTEGER NOT NULL)");
    }

    // Upgrades the schema without losing data. The old version dropped every
    // table here, which would have erased all accounts and inventory.
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            migrateUsersToHashedPasswords(db);
        }
    }

    private static String createUsersTableSql(String tableName) {
        return "CREATE TABLE " + tableName + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                COL_PASSWORD_HASH + " TEXT NOT NULL, " +
                COL_SALT + " TEXT NOT NULL)";
    }

    // Version 1 to 2: copy every account into a new table, hashing each plain
    // text password with a new salt, then replace the old table. Existing users
    // keep the same login, and no plain text password remains on the device.
    // SQLiteOpenHelper runs onUpgrade inside a transaction, so this is all or nothing.
    private void migrateUsersToHashedPasswords(SQLiteDatabase db) {
        String tempTable = TABLE_USERS + "_v2";
        db.execSQL("DROP TABLE IF EXISTS " + tempTable);
        db.execSQL(createUsersTableSql(tempTable));

        try (Cursor cursor = db.query(TABLE_USERS,
                new String[]{COL_USERNAME, COL_LEGACY_PASSWORD},
                null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                String username = cursor.getString(0);
                String plainPassword = cursor.getString(1);
                if (username == null || plainPassword == null) {
                    continue;
                }
                String salt = PasswordHasher.generateSalt();
                ContentValues values = new ContentValues();
                values.put(COL_USERNAME, username);
                values.put(COL_PASSWORD_HASH, PasswordHasher.hash(plainPassword, salt));
                values.put(COL_SALT, salt);
                db.insert(tempTable, null, values);
            }
        }

        db.execSQL("DROP TABLE " + TABLE_USERS);
        db.execSQL("ALTER TABLE " + tempTable + " RENAME TO " + TABLE_USERS);
    }

    // ----- User account methods -----

    // Returns true if the username already exists (not case sensitive).
    public boolean userExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USERNAME + " = ?", new String[]{username},
                null, null, null)) {
            return cursor.getCount() > 0;
        }
    }

    // Adds a new user with an already hashed password. Returns true on success.
    public boolean insertUser(String username, String passwordHash, String salt) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD_HASH, passwordHash);
        values.put(COL_SALT, salt);
        return db.insert(TABLE_USERS, null, values) != -1;
    }

    // Returns the stored hash and salt for a username, or null if there is no
    // such user. The password check itself happens in the repository.
    public StoredCredentials getCredentials(String username) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS,
                new String[]{COL_PASSWORD_HASH, COL_SALT},
                COL_USERNAME + " = ?", new String[]{username},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                return new StoredCredentials(cursor.getString(0), cursor.getString(1));
            }
            return null;
        }
    }

    // ----- Inventory item methods -----

    // Adds a new item and returns its row id, or -1 if the insert failed.
    public long insertItem(String name, int quantity) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ITEM_NAME, name);
        values.put(COL_ITEM_QTY, quantity);
        return db.insert(TABLE_INVENTORY, null, values);
    }

    // Returns every item, sorted by name.
    public List<InventoryItem> getAllItems() {
        List<InventoryItem> items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_INVENTORY,
                new String[]{COL_ITEM_ID, COL_ITEM_NAME, COL_ITEM_QTY},
                null, null, null, null, COL_ITEM_NAME + " COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) {
                items.add(new InventoryItem(cursor.getInt(0), cursor.getString(1),
                        cursor.getInt(2)));
            }
        }
        return items;
    }

    // Updates one item's quantity. Returns true if a row was changed.
    public boolean updateQuantity(int id, int newQuantity) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ITEM_QTY, newQuantity);
        return db.update(TABLE_INVENTORY, values, COL_ITEM_ID + " = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    // Removes one item. Returns true if a row was deleted.
    public boolean deleteItem(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_INVENTORY, COL_ITEM_ID + " = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    // Hash and salt read from the users table for one account.
    public static final class StoredCredentials {
        public final String passwordHash;
        public final String salt;

        StoredCredentials(String passwordHash, String salt) {
            this.passwordHash = passwordHash;
            this.salt = salt;
        }
    }
}
