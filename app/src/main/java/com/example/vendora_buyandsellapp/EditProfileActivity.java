package com.example.vendora_buyandsellapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private static final String TAG = "EditProfileActivity";
    private static final String DB_URL = "https://vendora-1b24e-default-rtdb.asia-southeast1.firebasedatabase.app";

    private View btnBack;
    private EditText etFullName, etEmail, etPhoneNumber, etAddress;
    private AppCompatButton btnCancelProfile, btnSaveProfile;

    private FirebaseAuth mAuth;
    private DatabaseReference mUserDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);

        // Window insets handling for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.edit_profile_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupListeners();
        loadExistingUserData();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        etPhoneNumber = findViewById(R.id.et_phone_number);
        etAddress = findViewById(R.id.et_address);

        btnCancelProfile = findViewById(R.id.btn_cancel_profile);
        btnSaveProfile = findViewById(R.id.btn_save_profile);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnCancelProfile.setOnClickListener(v -> finish());
        btnSaveProfile.setOnClickListener(v -> handleSaveProfile());
    }

    private void loadExistingUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please log in to edit your profile.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String email = currentUser.getEmail();
        if (!TextUtils.isEmpty(email)) {
            etEmail.setText(email);
        }

        String displayName = currentUser.getDisplayName();
        if (!TextUtils.isEmpty(displayName)) {
            etFullName.setText(displayName);
        }

        try {
            mUserDatabase = FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(currentUser.getUid());
        } catch (Exception e) {
            mUserDatabase = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid());
        }

        mUserDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String fullName = snapshot.child("fullName").getValue(String.class);
                    String phone = snapshot.child("phoneNumber").getValue(String.class);
                    String address = snapshot.child("address").getValue(String.class);

                    if (!TextUtils.isEmpty(fullName)) {
                        etFullName.setText(fullName);
                    }
                    if (!TextUtils.isEmpty(phone)) {
                        etPhoneNumber.setText(phone);
                    }
                    if (!TextUtils.isEmpty(address)) {
                        etAddress.setText(address);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to fetch profile data: " + error.getMessage());
            }
        });
    }

    private void handleSaveProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(EditProfileActivity.this, LoginActivity.class));
            finish();
            return;
        }

        String fullName = etFullName.getText().toString().trim();
        String phoneNumber = etPhoneNumber.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Full name is required");
            etFullName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(phoneNumber)) {
            etPhoneNumber.setError("Phone number is required");
            etPhoneNumber.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(address)) {
            etAddress.setError("Address is required");
            etAddress.requestFocus();
            return;
        }

        btnSaveProfile.setEnabled(false);

        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName);
        updates.put("phoneNumber", phoneNumber);
        updates.put("address", address);

        mUserDatabase.updateChildren(updates)
                .addOnCompleteListener(this, task -> {
                    btnSaveProfile.setEnabled(true);
                    if (task.isSuccessful()) {
                        // Update Firebase Auth Display Name
                        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                .setDisplayName(fullName)
                                .build();
                        currentUser.updateProfile(profileUpdates);

                        Toast.makeText(EditProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Exception e = task.getException();
                        String errorMsg = e != null ? e.getMessage() : "Failed to update profile";
                        Toast.makeText(EditProfileActivity.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }
}