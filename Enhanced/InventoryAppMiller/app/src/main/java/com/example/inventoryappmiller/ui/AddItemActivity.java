package com.example.inventoryappmiller.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.inventoryappmiller.R;

// Screen for adding a new item. Hands the raw text to AddItemViewModel,
// shows any validation message, and closes only after the item is saved.
public class AddItemActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        EditText editItemName = findViewById(R.id.editItemName);
        EditText editItemQty = findViewById(R.id.editItemQty);
        Button buttonSaveItem = findViewById(R.id.buttonSaveItem);

        AddItemViewModel viewModel = new ViewModelProvider(this).get(AddItemViewModel.class);

        buttonSaveItem.setOnClickListener(v -> viewModel.addItem(
                editItemName.getText().toString(), editItemQty.getText().toString()));

        viewModel.getMessage().observe(this, event -> {
            String text = event.getContentIfNotHandled();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getSaved().observe(this, event -> {
            Boolean saved = event.getContentIfNotHandled();
            if (saved != null && saved) {
                Toast.makeText(this, R.string.msg_item_added, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
