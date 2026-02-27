package com.example.dairyconnect;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ManageBroadcastActivity extends AppCompatActivity {

    RecyclerView rvBroadcastCustomers;
    Button btnSaveBroadcast;

    FirebaseFirestore firestore;

    List<CustomerModel> customerList = new ArrayList<>();
    Set<String> selectedCustomerIds = new HashSet<>();

    BroadcastCustomerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_broadcast);

        rvBroadcastCustomers = findViewById(R.id.rvBroadcastCustomers);
        btnSaveBroadcast = findViewById(R.id.btnSaveBroadcast);

        firestore = FirebaseFirestore.getInstance();

        adapter = new BroadcastCustomerAdapter(customerList, selectedCustomerIds);
        rvBroadcastCustomers.setLayoutManager(new LinearLayoutManager(this));
        rvBroadcastCustomers.setAdapter(adapter);

        loadBroadcastList();
        loadCustomers();

        btnSaveBroadcast.setOnClickListener(v -> saveBroadcastList());
    }

    private void loadBroadcastList() {
        firestore.collection("broadcast_list")
                .document("config")
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<String> savedIds =
                                (List<String>) documentSnapshot.get("customerIds");
                        if (savedIds != null) {
                            selectedCustomerIds.addAll(savedIds);
                        }
                    }
                });
    }

    private void loadCustomers() {
        firestore.collection("users")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    customerList.clear();
                    for (var doc : querySnapshot.getDocuments()) {
                        customerList.add(
                                new CustomerModel(
                                        doc.getId(),
                                        doc.getString("fullName"),
                                        doc.getString("email")
                                )
                        );
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    private void saveBroadcastList() {
        Map<String, Object> data = new HashMap<>();
        data.put("customerIds", new ArrayList<>(selectedCustomerIds));

        firestore.collection("broadcast_list")
                .document("config")
                .set(data)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this,
                                "Broadcast list saved",
                                Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to save",
                                Toast.LENGTH_SHORT).show()
                );
    }
}
