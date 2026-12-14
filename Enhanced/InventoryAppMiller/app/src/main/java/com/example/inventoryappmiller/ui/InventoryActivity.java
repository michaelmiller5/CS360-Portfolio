package com.example.inventoryappmiller.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventoryappmiller.R;
import com.example.inventoryappmiller.data.AlertSettings;
import com.example.inventoryappmiller.data.InventoryItem;
import com.example.inventoryappmiller.util.InputValidator;
import com.example.inventoryappmiller.util.ValidationResult;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

// Inventory list screen. Observes InventoryViewModel for the list, messages,
// and out-of-stock events, and forwards row button presses to it. Also owns
// the Android-specific pieces: SMS permission, sending the alert, and dialogs.
public class InventoryActivity extends AppCompatActivity
        implements InventoryAdapter.ItemActionListener {

    private InventoryViewModel viewModel;
    private AlertSettings alertSettings;

    // Modern replacement for onRequestPermissionsResult and request codes.
    private final ActivityResultLauncher<String> smsPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted ->
                    Toast.makeText(this, granted ? R.string.msg_sms_enabled
                            : R.string.msg_sms_disabled, Toast.LENGTH_SHORT).show());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        viewModel = new ViewModelProvider(this).get(InventoryViewModel.class);
        alertSettings = new AlertSettings(this);

        // One adapter for the life of the screen. New lists are submitted to it
        // instead of creating a new adapter on every reload.
        InventoryAdapter adapter = new InventoryAdapter(this);
        RecyclerView recyclerInventory = findViewById(R.id.recyclerInventory);
        recyclerInventory.setLayoutManager(new LinearLayoutManager(this));
        recyclerInventory.setAdapter(adapter);

        Button buttonAddItem = findViewById(R.id.buttonAddItem);
        buttonAddItem.setOnClickListener(v ->
                startActivity(new Intent(InventoryActivity.this, AddItemActivity.class)));

        Button buttonAlertNumber = findViewById(R.id.buttonAlertNumber);
        buttonAlertNumber.setOnClickListener(v -> showAlertNumberDialog());

        viewModel.getItems().observe(this, adapter::submitList);

        viewModel.getMessage().observe(this, event -> {
            String text = event.getContentIfNotHandled();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getOutOfStock().observe(this, event -> {
            String itemName = event.getContentIfNotHandled();
            if (itemName != null) {
                sendLowStockAlert(itemName);
            }
        });

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS);
        }
    }

    // Refresh when returning from the Add Item screen so new items appear.
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadItems();
    }

    // ----- Row actions from the adapter -----

    @Override
    public void onIncrease(InventoryItem item) {
        viewModel.increaseQuantity(item);
    }

    @Override
    public void onDecrease(InventoryItem item) {
        viewModel.decreaseQuantity(item);
    }

    // Deleting cannot be undone, so ask first.
    @Override
    public void onDelete(InventoryItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, item.getName()))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) ->
                        viewModel.deleteItem(item))
                .show();
    }

    // ----- SMS alerts -----

    // Sends the low-stock SMS only when permission is granted and a number has
    // been set. If either is missing the app keeps working and says why.
    private void sendLowStockAlert(String itemName) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        if (!alertSettings.hasAlertNumber()) {
            Toast.makeText(this, R.string.msg_no_alert_number, Toast.LENGTH_LONG).show();
            return;
        }
        String message = getString(R.string.sms_low_stock, itemName);
        try {
            SmsManager smsManager = getSystemService(SmsManager.class);
            smsManager.sendTextMessage(alertSettings.getAlertNumber(), null, message, null, null);
            Toast.makeText(this, getString(R.string.msg_sms_sent, itemName),
                    Toast.LENGTH_SHORT).show();
        } catch (RuntimeException e) {
            Toast.makeText(this, R.string.msg_sms_failed, Toast.LENGTH_SHORT).show();
        }
    }

    // Lets the user set or change the number that alerts are sent to.
    private void showAlertNumberDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_PHONE);
        input.setHint(R.string.hint_alert_number);
        input.setText(alertSettings.getAlertNumber());

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_alert_number_title)
                .setView(input)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String raw = input.getText().toString();
                    ValidationResult check = InputValidator.validatePhoneNumber(raw);
                    if (check.isValid()) {
                        alertSettings.setAlertNumber(InputValidator.normalizePhoneNumber(raw));
                        Toast.makeText(this, R.string.msg_alert_number_saved,
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, check.getErrorMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }
}
