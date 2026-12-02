package com.example.vendora_buyandsellapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivProfilePicture;
    private TextView tvProfileName, tvProfileEmail, btnEditProfile;
    private TextView tvInfoName, tvInfoEmail, tvInfoPhone, tvInfoAddress;
    private View btnOptionMyListings, btnOptionMyFavorites, btnOptionAccountDetails, btnLogout;

    private FirebaseAuth mAuth;
    private DatabaseReference mUserDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        // Window insets handling for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profile_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupListeners();
        setupBottomNavigation();
        loadUserProfile();
    }

    private void initViews() {
        ivProfilePicture = findViewById(R.id.iv_profile_picture);
        tvProfileName = findViewById(R.id.tv_profile_name);
        tvProfileEmail = findViewById(R.id.tv_profile_email);
        btnEditProfile = findViewById(R.id.btn_edit_profile);

        tvInfoName = findViewById(R.id.tv_info_name);
        tvInfoEmail = findViewById(R.id.tv_info_email);
        tvInfoPhone = findViewById(R.id.tv_info_phone);
        tvInfoAddress = findViewById(R.id.tv_info_address);

        btnOptionMyListings = findViewById(R.id.btn_option_my_listings);
        btnOptionMyFavorites = findViewById(R.id.btn_option_my_favorites);
        btnOptionAccountDetails = findViewById(R.id.btn_option_account_details);

        btnLogout = findViewById(R.id.btn_logout);
    }

    private void loadUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        // Default initial values from currentUser
        String emailStr = currentUser.getEmail();
        String nameStr = currentUser.getDisplayName();

        if (!TextUtils.isEmpty(emailStr)) {
            tvProfileEmail.setText(emailStr);
            tvInfoEmail.setText(emailStr);
        }

        if (!TextUtils.isEmpty(nameStr)) {
            tvProfileName.setText(nameStr);
            tvInfoName.setText(nameStr);
        } else if (!TextUtils.isEmpty(emailStr) && emailStr.contains("@")) {
            String uname = emailStr.substring(0, emailStr.indexOf("@"));
            tvProfileName.setText(uname);
            tvInfoName.setText(uname);
        }

        // Query Firebase Realtime Database node Users/{uid}
        try {
            mUserDatabase = FirebaseDatabase.getInstance("https://vendora-1b24e-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("Users").child(currentUser.getUid());
        } catch (Exception e) {
            mUserDatabase = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid());
        }
        mUserDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String fullName = snapshot.child("fullName").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);
                    String phone = snapshot.child("phoneNumber").getValue(String.class);
                    String address = snapshot.child("address").getValue(String.class);

                    if (!TextUtils.isEmpty(fullName)) {
                        tvProfileName.setText(fullName);
                        tvInfoName.setText(fullName);
                    }

                    if (!TextUtils.isEmpty(email)) {
                        tvProfileEmail.setText(email);
                        tvInfoEmail.setText(email);
                    }

                    tvInfoPhone.setText(!TextUtils.isEmpty(phone) ? maskPhoneNumber(phone) : "Not provided");
                    tvInfoAddress.setText(!TextUtils.isEmpty(address) ? address : "Not provided");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Keep initial authentication profile values
            }
        });
    }

    private String maskPhoneNumber(String rawPhone) {
        if (TextUtils.isEmpty(rawPhone)) return "Not provided";
        if (rawPhone.length() >= 4) {
            return rawPhone.substring(0, 2) + "*********";
        }
        return rawPhone;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserProfile();
    }

    private void setupListeners() {
        btnEditProfile.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class)));

        btnOptionMyListings.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, MyListingsActivity.class)));

        btnOptionMyFavorites.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, FavoritesActivity.class)));

        btnOptionAccountDetails.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class)));

        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.logout_dialog_title)
                    .setMessage(R.string.logout_dialog_msg)
                    .setPositiveButton("Logout", (dialog, which) -> {
                        mAuth.signOut();
                        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void setupBottomNavigation() {
        findViewById(R.id.nav_item_home).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.nav_item_saved).setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, FavoritesActivity.class)));

        findViewById(R.id.nav_item_sell).setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, CreateListingActivity.class)));

        findViewById(R.id.nav_item_inbox).setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, InboxActivity.class)));

        findViewById(R.id.nav_item_profile).setOnClickListener(v ->
                Toast.makeText(ProfileActivity.this, "Profile", Toast.LENGTH_SHORT).show());
    }
}