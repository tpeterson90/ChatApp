package com.example.chat1104.activities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.chat1104.adapters.ChatAdapter;
import com.example.chat1104.databinding.ActivityChatBinding;
import com.example.chat1104.models.ChatMessage;
import com.example.chat1104.models.User;
import com.example.chat1104.utilities.Constraints;
import com.example.chat1104.utilities.PreferenceManager;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;


public class ChatActivity extends AppCompatActivity {

    private ActivityChatBinding binding;
    private User receiverUser;
    private List<ChatMessage> chatMessages;
    private ChatAdapter chatAdapter;
    private PreferenceManager preferenceManager;
    private FirebaseFirestore database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        loadReceiverDetails();
        setListeners();
        init();
        ListenMessage();
    }

    private void init(){
        preferenceManager = new PreferenceManager(getApplicationContext());
        chatMessages = new ArrayList<>();
        chatAdapter = new ChatAdapter(
                chatMessages,
                getBitmapFromEncodedString((receiverUser.image)),
                preferenceManager.getString(Constraints.KEY_USER_ID)
        );
        binding.chatRecyclerView.setAdapter((chatAdapter));
        database = FirebaseFirestore.getInstance();
    }

    private void sendMessages(){
        HashMap<Object, Object> message = new HashMap<>();

        message.put(Constraints.KEY_SENDER_ID, preferenceManager.getString(Constraints.KEY_USER_ID));
        message.put(Constraints.KEY_RECEIVER_Id, receiverUser.id);
        message.put(Constraints.KEY_MESSAGE, binding.inputMessage.getText().toString());
        message.put(Constraints.KEY_TIMESTAMP, new Date());

        database.collection(Constraints.KEY_COLLECTION_CHAT).add(message);
        binding.inputMessage.setText(null);
    }

    private void ListenMessage(){
        database.collection(Constraints.KEY_COLLECTION_CHAT)
                .whereEqualTo(Constraints.KEY_SENDER_ID,
                        preferenceManager.getString(Constraints.KEY_USER_ID))
                .whereEqualTo(Constraints.KEY_RECEIVER_Id,receiverUser.id)
                .addSnapshotListener(eventListener);

        database.collection(Constraints.KEY_COLLECTION_CHAT)
                .whereEqualTo(Constraints.KEY_SENDER_ID,
                        receiverUser.id)
                .whereEqualTo(Constraints.KEY_RECEIVER_Id, preferenceManager.getString(Constraints.KEY_USER_ID))
                        .addSnapshotListener(eventListener);
    }

    private final EventListener<QuerySnapshot> eventListener = ((value, error) ->{
        if(error != null){
            return;
        }
        if (value != null){
            int count = chatMessages.size();
            for (DocumentChange documentChange:value.getDocumentChanges()){
                if(documentChange.getType() == DocumentChange.Type.ADDED){
                    ChatMessage chatMessage = new ChatMessage();
                    chatMessage.senderId = documentChange.getDocument().getString(Constraints.KEY_SENDER_ID);
                    chatMessage.receiverId = documentChange.getDocument().getString(Constraints.KEY_RECEIVER_Id);
                    chatMessage.message = documentChange.getDocument().getString(Constraints.KEY_MESSAGE);
                    chatMessage.dateTime = getReadableDateTime(documentChange.
                            getDocument().getDate(Constraints.KEY_TIMESTAMP));

                    chatMessage.dateObject = documentChange.getDocument().getDate(Constraints.KEY_TIMESTAMP);
                    chatMessages.add(chatMessage);
                }
            }

            Collections.sort(chatMessages,(obj1, obj2) -> obj1.dateObject.compareTo(obj2.dateObject));
            if(count == 0){
                chatAdapter.notifyDataSetChanged();
            }else{
                chatAdapter.notifyItemChanged(chatMessages.size(), chatMessages.size());
                binding.chatRecyclerView.smoothScrollToPosition(chatMessages.size());

            }
            binding.chatRecyclerView.setVisibility(View.VISIBLE);
        }
        binding.progressBar.setVisibility(View.GONE);
    });

    private Bitmap getBitmapFromEncodedString(String encodedImage){
        byte[] bytes = android.util.Base64.decode(encodedImage, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    private void loadReceiverDetails(){
        receiverUser = (User) getIntent().getSerializableExtra(Constraints.KEY_USER);
        binding.textName.setText(receiverUser.name);
    }
    private void setListeners() {
        binding.imageBack.setOnClickListener(v -> onBackPressed());

        binding.layoutSend.setOnClickListener(v -> sendMessages());
    }

    private String getReadableDateTime(Date date){
        return new SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(date);
    }
}