package com.example.chat1104.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.chat1104.adapters.UserAdapter;
import com.example.chat1104.databinding.ActivityUserBinding;
import com.example.chat1104.listeners.UserListener;
import com.example.chat1104.models.User;
import com.example.chat1104.utilities.Constraints;
import com.example.chat1104.utilities.PreferenceManager;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
/**
 * Activity that displays a list of users available to chat with.
 */
public class userActivity extends AppCompatActivity implements UserListener {

    private ActivityUserBinding binding;
    private PreferenceManager preferenceManager;
    /**
     * Sets up activity, initializes listeners, and loads the users.
     * @param savedInstanceState saved activity state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserBinding.inflate(getLayoutInflater());
        preferenceManager = new PreferenceManager(getApplicationContext());
        setContentView(binding.getRoot());
        setListeners();
        getUsers();

    }
    /**
     * Back button listener.
     */
    private void setListeners(){
        binding.imageBack.setOnClickListener(v -> onBackPressed());
    }
    /**
     * Gets users from Firebase and displays in the RecyclerView.
     * Excludes the currently signed-in user.
     */
    private void getUsers(){
        loading(true);
        FirebaseFirestore database = FirebaseFirestore.getInstance();
        database.collection(Constraints.KEY_COLLECTION_USERS).get()
                .addOnCompleteListener(task -> {
                    loading(false);
                    String currentUserId = preferenceManager.getString(Constraints.KEY_USER_ID);
                    if(task.isSuccessful() && task.getResult()!=null){
                        List<User> users = new ArrayList<>();
                        for (QueryDocumentSnapshot queryDocumentSnapshot : task.getResult()){
                            if(currentUserId.equals(queryDocumentSnapshot.getId())){
                                continue;
                            }
                            User user = new User();
                            user.name = queryDocumentSnapshot.getString(Constraints.KEY_FIRST_NAME);
                            user.email = queryDocumentSnapshot.getString(Constraints.KEY_EMAIL);
                            user.image = queryDocumentSnapshot.getString(Constraints.KEY_IMAGE);
                            user.token = queryDocumentSnapshot.getString(Constraints.KEY_FCM_TOKEN);
                            user.id = queryDocumentSnapshot.getId();
                            users.add(user);
                        }
                        if(users.size()>0) {
                            UserAdapter userAdapter = new UserAdapter(users, this);
                            binding.usersRecylcerView.setAdapter(userAdapter);
                            binding.usersRecylcerView.setVisibility(View.VISIBLE);
                        }else{
                            showErrorMessage("No user available");
                        }
                    }else{
                        showErrorMessage("No user available");
                    }
                });
    }
    /**
     * Displays error message when no users available.
     * @param message message to display
     */
    private void showErrorMessage(String message){
        binding.textErrorMessage.setText(message);
        binding.textErrorMessage.setVisibility(View.VISIBLE);
    }

    private void loading(Boolean isLoading){
        if(isLoading) {
            binding.progressBar.setVisibility(View.VISIBLE);
        }else{
            binding.progressBar.setVisibility(View.INVISIBLE);
        }
    }
    /**
     * Opens the chat activity when user is selected.
     * @param user selected user
     */
    @Override
    public void onUserClicked(User user) {
        Intent intent = new Intent(getApplicationContext(), ChatActivity.class);
        intent.putExtra(Constraints.KEY_USER, user);
        startActivity(intent);
        finish();
    }
}