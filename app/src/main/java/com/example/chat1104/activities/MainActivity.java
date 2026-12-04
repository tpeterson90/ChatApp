package com.example.chat1104.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Toast;
import com.example.chat1104.utilities.PreferenceManager;

import androidx.appcompat.app.AppCompatActivity;

import com.example.chat1104.databinding.ActivityMainBinding;
import com.example.chat1104.utilities.Constraints;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;

/**
 *Main activity displays current user information.
 * Handles navigation to user list, signing out, and
 * updating user's Firebase token
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private PreferenceManager preferenceManager;

    /**
     * Initializes main activity, loads user details,
     * retrieves message token, and sets click listener
     * @param savedInstanceState previously saved activity
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        preferenceManager = new PreferenceManager(getApplicationContext());
        loadUserDetails();
        getToken();
        setListeners();
    }

    /**
     * Sets click listener for signing out and starting new chat
     */
    private void setListeners(){
        binding.imageSignOut.setOnClickListener(v -> signOut());

        binding.fabNewChat.setOnClickListener(v ->
                startActivity(new Intent(getApplicationContext(), userActivity.class)));
    }

    /**
     * Loads current user's name and image
     * Decodes stored image and displays
     */
    private void loadUserDetails(){
        binding.textName.setText(preferenceManager.getString(Constraints.KEY_FIRST_NAME));
        byte[] bytes = Base64.decode(preferenceManager.getString(Constraints.KEY_IMAGE), Base64.DEFAULT);
        Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        binding.imageProfile.setImageBitmap(bitmap);
    }

    /**
     * Displays toast message
     */
    private void showToast(String message){
        Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }

    /**
     * Gets firebase token
     */
    private void getToken(){
        FirebaseMessaging.getInstance().getToken().addOnSuccessListener(this::updateToken);
    }

    /**
     * Updates current user's token in firebase
     * Displays message if updates
     * @param token firebase token
     */
    private void updateToken(String token){
        FirebaseFirestore database = FirebaseFirestore.getInstance();
        DocumentReference documentReference = database.collection(Constraints.KEY_COLLECTION_USERS)
                .document(preferenceManager.getString(Constraints.KEY_USER_ID));
        documentReference.update(Constraints.KEY_FCM_TOKEN,token)
                .addOnSuccessListener(unused -> showToast("Token updated successfully"))
                .addOnFailureListener(e -> showToast("Unable to update Token"));
    }

    /**
     * Signs out current user and navigates back to sign in
     */
    private void signOut(){
        showToast("Signing out ...");
        FirebaseFirestore database = FirebaseFirestore.getInstance();
        DocumentReference documentReference = database.collection(Constraints.KEY_COLLECTION_USERS)
                .document(preferenceManager.getString(Constraints.KEY_USER_ID));
        HashMap<String,Object> updates = new HashMap<>();
        updates.put(Constraints.KEY_FCM_TOKEN, FieldValue.delete());
        documentReference.update(updates)
                .addOnSuccessListener(unused ->{
                    preferenceManager.clear();
                    startActivity(new Intent((getApplicationContext()), SignInActivity.class));
                    finish();
                }).addOnFailureListener(e -> showToast("Unable to sign out"));
    }
}