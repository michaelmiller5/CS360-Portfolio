package com.example.inventoryappmiller.data;

import android.content.Context;
import android.content.SharedPreferences;

// Stores the phone number that low-stock SMS alerts are sent to. Replaces
// the number that used to be hardcoded in InventoryActivity.
public class AlertSettings {

    private static final String PREFS_NAME = "alert_settings";
    private static final String KEY_ALERT_NUMBER = "alert_number";

    private final SharedPreferences prefs;

    public AlertSettings(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // Returns the saved number, or an empty string if none has been set.
    public String getAlertNumber() {
        return prefs.getString(KEY_ALERT_NUMBER, "");
    }

    public boolean hasAlertNumber() {
        return !getAlertNumber().isEmpty();
    }

    public void setAlertNumber(String number) {
        prefs.edit().putString(KEY_ALERT_NUMBER, number).apply();
    }
}
