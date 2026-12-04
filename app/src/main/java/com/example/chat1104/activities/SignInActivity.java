package com.example.chat1104.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;



import com.example.chat1104.databinding.ActivitySignInBinding;
import com.example.chat1104.utilities.Constraints;
import com.example.chat1104.utilities.PreferenceManager;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Activity that allows users to sign in to their account.
 */
public class SignInActivity extends AppCompatActivity {

    private ActivitySignInBinding binding;
    private PreferenceManager preferenceManager;

    /**
     * Sets up the activity and initializes the listeners.
     * @param savedInstanceState saved activity
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivitySignInBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        preferenceManager = new PreferenceManager(getApplicationContext());
        setListeners();
    }
    /**
     * Sets up the buttons for creating an account and signing in.
     */
    private void setListeners() {
        binding.textCreateNewAccount.setOnClickListener(v ->
                startActivity(new Intent(getApplicationContext(), SignUpActivity.class)));
        binding.buttonSignIn.setOnClickListener(v -> {
            if (isValidSignInDetails()) {
                signIn();
            }
        });
    }
    /**
     * Displays a short message to the user
     * @param message message to display
     */
    private void showToast(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }
    /**
     * Checks if email and password fields are filled out correctly.
     * @return true if the information is valid, false otherwise
     */
    private boolean isValidSignInDetails() {
        if (binding.inputEmail.getText().toString().trim().isEmpty()) {
            showToast("Enter email");
            return false;
        }else if (!Patterns.EMAIL_ADDRESS.matcher(binding.inputEmail.getText().toString()).matches()) {
            showToast("Enter valid email address");
            return false;
        } else if (binding.inputPassword.getText().toString().trim().isEmpty()) {
            showToast("Enter password");
            return false;
        }else{
            return true;
        }
    }
    /**
     * Checks the user's email and password in Firestore.
     * If successful, saves the user information and opens MainActivity.
     */
    private void signIn() {
        loading(true);
        FirebaseFirestore database = FirebaseFirestore.getInstance();
        database.collection(Constraints.KEY_COLLECTION_USERS)
                .whereEqualTo(Constraints.KEY_EMAIL, binding.inputEmail.getText().toString())
                .whereEqualTo(Constraints.KEY_PASSWORD, binding.inputPassword.getText().toString())
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null
                            && task.getResult().getDocuments().size() > 0) {
                        DocumentSnapshot documentSnapshot = task.getResult().getDocuments().get(0);

                        preferenceManager.putBoolean(Constraints.KEY_IS_SIGNED_IN, true);
                        preferenceManager.putString(Constraints.KEY_USER_ID, documentSnapshot.getId());
                        preferenceManager.putString(Constraints.KEY_FIRST_NAME, documentSnapshot.getString(Constraints.KEY_FIRST_NAME));
                        preferenceManager.putString(Constraints.KEY_LAST_NAME, documentSnapshot.getString(Constraints.KEY_LAST_NAME));
                        preferenceManager.putString(Constraints.KEY_IMAGE, documentSnapshot.getString(Constraints.KEY_IMAGE));

                        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);

                    }
                    else {
                        loading(false);
                        showToast("Unable to sign in");
                    }
                });
    }
    /**
     * Shows or hides the loading indicator while signing in.
     * @param isLoading true to show loading, false to hide it
     */
    private void loading(Boolean isLoading) {
        if (isLoading) {
            binding.buttonSignIn.setVisibility(View.INVISIBLE);
            binding.progressBar.setVisibility(View.VISIBLE);
        } else {
            binding.buttonSignIn.setVisibility(View.VISIBLE);
            binding.progressBar.setVisibility(View.INVISIBLE);
        }
    }

}