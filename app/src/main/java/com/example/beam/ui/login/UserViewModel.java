package com.example.beam.ui.login;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.beam.data.User;
import com.example.beam.data.UserRepository;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserViewModel extends AndroidViewModel {
    private UserRepository repository;
    private LiveData<User> currentUser;
    private MutableLiveData<User> loggedInUser = new MutableLiveData<>();
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "beam_prefs";
    private static final String KEY_USER_EMAIL = "logged_in_email";

    public UserViewModel(@NonNull Application application) {
        super(application);
        repository = new UserRepository(application);
        currentUser = repository.getCurrentUser();
        sharedPreferences = application.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        
        checkExistingLogin();
    }

    private void checkExistingLogin() {
        String email = sharedPreferences.getString(KEY_USER_EMAIL, null);
        if (email != null) {
            executorService.execute(() -> {
                User user = repository.getUserByEmail(email);
                if (user != null) {
                    loggedInUser.postValue(user);
                }
            });
        }
    }

    public void signUp(String name, String email, String password) {
        User user = new User(name, email, password);
        repository.insert(user);
    }

    public void login(String email, String password) {
        executorService.execute(() -> {
            User user = repository.login(email, password);
            if (user != null) {
                sharedPreferences.edit().putString(KEY_USER_EMAIL, email).apply();
                loggedInUser.postValue(user);
            } else {
                loggedInUser.postValue(null);
            }
        });
    }

    public void updateProfile(String newName) {
        User current = loggedInUser.getValue();
        if (current != null) {
            current.setName(newName);
            repository.update(current);
            loggedInUser.postValue(current);
        }
    }

    public LiveData<User> getCurrentUser() {
        return currentUser;
    }

    public LiveData<User> getLoggedInUser() {
        return loggedInUser;
    }

    public void logout() {
        sharedPreferences.edit().remove(KEY_USER_EMAIL).apply();
        loggedInUser.setValue(null);
    }
}