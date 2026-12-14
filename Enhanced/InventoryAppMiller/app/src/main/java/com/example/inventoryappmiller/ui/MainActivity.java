package com.example.inventoryappmiller.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.inventoryappmiller.R;

// Login screen. Only reads the fields, forwards them to LoginViewModel, and
// reacts to the results. Validation, hashing, and database access happen in
// the ViewModel and UserRepository.
public class MainActivity extends AppCompatActivity {

    private EditText editUsername;
    private EditText editPassword;
    private Button buttonLogin;
    private Button buttonCreateAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonCreateAccount = findViewById(R.id.buttonCreateAccount);

        LoginViewModel viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        // Passwords are not trimmed, so spaces the user typed stay part of the password.
        buttonLogin.setOnClickListener(v -> viewModel.login(
                editUsername.getText().toString(), editPassword.getText().toString()));
        buttonCreateAccount.setOnClickListener(v -> viewModel.register(
                editUsername.getText().toString(), editPassword.getText().toString()));

        // Disable both buttons while a request is running to prevent double submits.
        viewModel.isBusy().observe(this, busy -> {
            boolean enabled = busy == null || !busy;
            buttonLogin.setEnabled(enabled);
            buttonCreateAccount.setEnabled(enabled);
        });

        viewModel.getMessage().observe(this, event -> {
            String text = event.getContentIfNotHandled();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getLoginSucceeded().observe(this, event -> {
            Boolean success = event.getContentIfNotHandled();
            if (success != null && success) {
                // Clear the password so it is not left on screen behind the inventory.
                editPassword.setText("");
                startActivity(new Intent(MainActivity.this, InventoryActivity.class));
            }
        });
    }
}
