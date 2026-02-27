package com.example.dairyconnect;

import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminDashboardActivity extends AppCompatActivity {

    RecyclerView rvCustomers;
    SwipeRefreshLayout swipeRefresh;

    Button btnLogout, btnManageBroadcast, btnSendBroadcast;
    EditText etBroadcast;
    TextView tvCharCount;

    FirebaseFirestore firestore;

    List<CustomerModel> customerList = new ArrayList<>();
    Map<String, Integer> unreadCountMap = new HashMap<>();

    CustomerAdapter adapter;

    private static final String CURRENT_USER = "admin";
    private static final int MAX_CHARS = 500;

    // 🔒 Refresh limit: max 2 per 15 seconds
    private long lastRefreshTime = 0;
    private int refreshCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        rvCustomers = findViewById(R.id.rvCustomers);
        swipeRefresh = findViewById(R.id.swipeRefresh);

        btnLogout = findViewById(R.id.btnLogout);
        btnManageBroadcast = findViewById(R.id.btnManageBroadcast);
        btnSendBroadcast = findViewById(R.id.btnSendBroadcast);
        etBroadcast = findViewById(R.id.etBroadcast);
        tvCharCount = findViewById(R.id.tvCharCount);

        firestore = FirebaseFirestore.getInstance();

        adapter = new CustomerAdapter(customerList, unreadCountMap, this);
        rvCustomers.setLayoutManager(new LinearLayoutManager(this));
        rvCustomers.setAdapter(adapter);

        SwipeRefreshLayout swipeRefresh = findViewById(R.id.swipeRefresh);

        swipeRefresh.setOnRefreshListener(() -> {
            loadCustomers();          // existing method
            swipeRefresh.setRefreshing(false);
        });


        loadCustomers();

        // 🔁 SWIPE TO REFRESH (RATE LIMITED)
        swipeRefresh.setOnRefreshListener(() -> {
            long now = SystemClock.elapsedRealtime();

            if (now - lastRefreshTime > 15_000) {
                refreshCount = 0;
            }

            if (refreshCount >= 2) {
                Toast.makeText(this,
                        "Please wait before refreshing again",
                        Toast.LENGTH_SHORT).show();
                swipeRefresh.setRefreshing(false);
                return;
            }

            refreshCount++;
            lastRefreshTime = now;

            loadCustomers();
            swipeRefresh.setRefreshing(false);
        });

        // 🔢 Character counter
        etBroadcast.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvCharCount.setText((MAX_CHARS - s.length()) + " characters left");
            }

            @Override public void afterTextChanged(Editable s) {}
        });

        btnManageBroadcast.setOnClickListener(v ->
                startActivity(new Intent(this, ManageBroadcastActivity.class))
        );

        btnSendBroadcast.setOnClickListener(v -> sendBroadcast());

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void loadCustomers() {
        firestore.collection("users")
                .get()
                .addOnSuccessListener(snapshot -> {

                    customerList.clear();
                    unreadCountMap.clear();

                    for (var doc : snapshot.getDocuments()) {
                        String customerId = doc.getId();

                        customerList.add(
                                new CustomerModel(
                                        customerId,
                                        doc.getString("fullName"),
                                        doc.getString("email")
                                )
                        );

                        listenUnread(customerId);
                    }

                    adapter.notifyDataSetChanged();
                });
    }

    // 🔹 READ-ONLY UNREAD LISTENER
    private void listenUnread(String customerId) {
        firestore.collection("chats")
                .document(customerId)
                .collection("messages")
                .addSnapshotListener((value, error) -> {
                    if (value == null) return;

                    int unread = 0;

                    for (var doc : value.getDocuments()) {
                        Boolean isDeleted = doc.getBoolean("isDeleted");
                        if (isDeleted != null && isDeleted) continue;

                        String sender = doc.getString("sender");
                        Long status = doc.getLong("status");

                        if (sender == null || status == null) continue;

                        if (!CURRENT_USER.equals(sender) && status < 2) {
                            unread++;
                        }
                    }

                    unreadCountMap.put(customerId, unread);
                    adapter.notifyDataSetChanged();
                });
    }

    public void clearUnreadImmediately(String customerId) {
        unreadCountMap.put(customerId, 0);
        adapter.notifyDataSetChanged();
    }


    // 🔹 BROADCAST SEND
    private void sendBroadcast() {
        String text = etBroadcast.getText().toString().trim();

        if (text.isEmpty()) {
            Toast.makeText(this, "Message cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (text.length() > MAX_CHARS) {
            Toast.makeText(this, "Max 500 characters allowed", Toast.LENGTH_SHORT).show();
            return;
        }

        firestore.collection("broadcast_list")
                .document("config")
                .get()
                .addOnSuccessListener(doc -> {

                    List<String> customerIds =
                            (List<String>) doc.get("customerIds");

                    if (customerIds == null || customerIds.isEmpty()) {
                        Toast.makeText(this, "No customers selected", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (String customerId : customerIds) {
                        firestore.collection("chats")
                                .document(customerId)
                                .collection("messages")
                                .add(new MessageModel(
                                        CURRENT_USER,
                                        text,
                                        System.currentTimeMillis(),
                                        "broadcast"
                                ));
                    }

                    etBroadcast.setText("");
                    tvCharCount.setText("500 characters left");
                    Toast.makeText(this, "Broadcast sent", Toast.LENGTH_SHORT).show();
                });
    }
}
