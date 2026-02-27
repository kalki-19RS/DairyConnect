package com.example.dairyconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class NameSetupActivity extends AppCompatActivity {

    EditText etFirstName, etLastName;
    Button btnSave;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_name_setup);

        // 🔥 UPDATED INPUTS
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        btnSave = findViewById(R.id.btnSave);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnSave.setOnClickListener(v -> {

            String firstName = etFirstName.getText().toString().trim();
            String lastName = etLastName.getText().toString().trim();

            if (firstName.isEmpty()) {
                etFirstName.setError("First name required");
                return;
            }

            // Last name optional (real-world friendly)
            if (lastName.isEmpty()) {
                lastName = "";
            }

            String uid = auth.getCurrentUser().getUid();
            String email = auth.getCurrentUser().getEmail();

            String fullName = firstName +
                    (lastName.isEmpty() ? "" : " " + lastName);

            // 🔥 USER DATA (CLEAN & FUTURE-PROOF)
            Map<String, Object> user = new HashMap<>();
            user.put("firstName", firstName);
            user.put("lastName", lastName);
            user.put("fullName", fullName);
            user.put("email", email);
            user.put("createdAt", System.currentTimeMillis());

            db.collection("users")
                    .document(uid)
                    .set(user)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this,
                                "Welcome " + firstName,
                                Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(this, CustomerChatActivity.class));
                        finish();
                    });
        });
    }
}
