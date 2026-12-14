package com.example.inventoryappmiller.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.inventoryappmiller.R;
import com.example.inventoryappmiller.data.UserRepository;
import com.example.inventoryappmiller.util.AppExecutors;
import com.example.inventoryappmiller.util.Event;
import com.example.inventoryappmiller.util.InputValidator;
import com.example.inventoryappmiller.util.ValidationResult;

// Holds the login screen's logic: validating input, logging in, and creating
// accounts. Hashing is slow on purpose, so it runs on a background thread
// and the screen only reacts to the results posted here.
public class LoginViewModel extends AndroidViewModel {

    private final UserRepository userRepository;

    private final MutableLiveData<Boolean> busy = new MutableLiveData<>(false);
    private final MutableLiveData<Event<String>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> loginSucceeded = new MutableLiveData<>();

    public LoginViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository(application);
    }

    // True while a login or registration is running, so buttons can be disabled.
    public LiveData<Boolean> isBusy() {
        return busy;
    }

    public LiveData<Event<String>> getMessage() {
        return message;
    }

    public LiveData<Event<Boolean>> getLoginSucceeded() {
        return loginSucceeded;
    }

    public void login(String rawUsername, String password) {
        ValidationResult check = InputValidator.validateLogin(rawUsername, password);
        if (!check.isValid()) {
            message.setValue(new Event<>(check.getErrorMessage()));
            return;
        }
        String username = rawUsername.trim();
        busy.setValue(true);
        AppExecutors.diskIO().execute(() -> {
            try {
                if (userRepository.login(username, password)) {
                    loginSucceeded.postValue(new Event<>(true));
                } else {
                    postMessage(R.string.msg_login_failed);
                }
            } catch (RuntimeException e) {
                postMessage(R.string.msg_unexpected_error);
            } finally {
                busy.postValue(false);
            }
        });
    }

    public void register(String rawUsername, String password) {
        ValidationResult check = InputValidator.validateNewAccount(rawUsername, password);
        if (!check.isValid()) {
            message.setValue(new Event<>(check.getErrorMessage()));
            return;
        }
        String username = rawUsername.trim();
        busy.setValue(true);
        AppExecutors.diskIO().execute(() -> {
            try {
                switch (userRepository.register(username, password)) {
                    case SUCCESS:
                        postMessage(R.string.msg_account_created);
                        break;
                    case USERNAME_TAKEN:
                        postMessage(R.string.msg_username_taken);
                        break;
                    default:
                        postMessage(R.string.msg_account_failed);
                        break;
                }
            } catch (RuntimeException e) {
                postMessage(R.string.msg_unexpected_error);
            } finally {
                busy.postValue(false);
            }
        });
    }

    private void postMessage(int stringRes) {
        message.postValue(new Event<>(getApplication().getString(stringRes)));
    }
}
