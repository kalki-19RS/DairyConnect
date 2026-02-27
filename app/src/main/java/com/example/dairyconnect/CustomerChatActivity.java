package com.example.dairyconnect;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class CustomerChatActivity extends AppCompatActivity {

    RecyclerView rvMessages;
    EditText etMessage;
    Button btnSend, btnLogout;
    TextView tvCustomerName, tvCharCount;

    FirebaseFirestore firestore;
    String customerId;

    private static final String CURRENT_USER = "customer";
    private static final int MAX_CHARS = 500;
    private boolean isChatVisible = false;

    List<MessageModel> messageList = new ArrayList<>();
    MessageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 🔥 CRITICAL FIX FOR KEYBOARD
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        setContentView(R.layout.activity_customer_chat);

        rvMessages = findViewById(R.id.rvMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnLogout = findViewById(R.id.btnLogout);
        tvCustomerName = findViewById(R.id.tvCustomerName);
        tvCharCount = findViewById(R.id.tvCharCount);

        firestore = FirebaseFirestore.getInstance();
        customerId = FirebaseAuth.getInstance().getUid();

        loadCustomerName();
        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        loadMessages();

        etMessage.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvCharCount.setText((MAX_CHARS - s.length()) + " characters left");
            }

            @Override public void afterTextChanged(Editable s) {}
        });

        btnSend.setOnClickListener(v -> sendMessage());

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override protected void onResume() { super.onResume(); isChatVisible = true; }
    @Override protected void onPause() { super.onPause(); isChatVisible = false; }

    private void loadCustomerName() {
        firestore.collection("users")
                .document(customerId)
                .get()
                .addOnSuccessListener(d -> {
                    if (d.exists())
                        tvCustomerName.setText("Customer : " + d.getString("fullName"));
                });
    }

    private void loadMessages() {
        firestore.collection("chats")
                .document(customerId)
                .collection("messages")
                .orderBy("timestamp")
                .addSnapshotListener((value, error) -> {
                    if (value == null) return;

                    messageList.clear();

                    value.getDocuments().forEach(doc -> {
                        MessageModel msg = doc.toObject(MessageModel.class);
                        if (msg == null) return;
                        if (Boolean.TRUE.equals(doc.getBoolean("isDeleted"))) return;

                        msg.setId(doc.getId());
                        messageList.add(msg);

                        if (isChatVisible
                                && "admin".equals(msg.getSender())
                                && msg.getStatus() == 0) {

                            doc.getReference().update("status", 2);
                        }
                    });

                    adapter = new MessageAdapter(messageList, CURRENT_USER, this::confirmDelete);
                    rvMessages.setAdapter(adapter);

                    if (!messageList.isEmpty())
                        rvMessages.scrollToPosition(adapter.getItemCount() - 1);
                });
    }

    private void sendMessage() {
        String text = etMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        firestore.collection("chats")
                .document(customerId)
                .collection("messages")
                .add(new MessageModel(
                        CURRENT_USER,
                        text,
                        System.currentTimeMillis(),
                        "normal"
                ));

        etMessage.setText("");
        tvCharCount.setText("500 characters left");
    }

    private void confirmDelete(String id) {
        new AlertDialog.Builder(this)
                .setTitle("Delete message?")
                .setPositiveButton("Delete", (d, w) ->
                        firestore.collection("chats")
                                .document(customerId)
                                .collection("messages")
                                .document(id)
                                .update("isDeleted", true))
                .setNegativeButton("Cancel", null)
                .show();
    }
}