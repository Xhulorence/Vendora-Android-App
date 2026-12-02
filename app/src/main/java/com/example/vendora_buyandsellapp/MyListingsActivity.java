package com.example.vendora_buyandsellapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MyListingsActivity extends AppCompatActivity implements MyListingsAdapter.OnListingClickListener {

    private View btnBack, btnAddListing, btnBuyMarketplace;
    private TextView tvTotalCount, tvBadgeCount, tvEmptyListings;
    private CheckBox cbTerms;

    private RecyclerView rvMyListings;
    private MyListingsAdapter adapter;
    private List<Product> myListingList;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_listings);

        // Window insets handling for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.my_listings_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        initDatabaseReference();

        initViews();
        setupListings();
        setupListeners();
        setupBottomNavigation();
        loadUserListingsFromFirebase();
    }

    private void initDatabaseReference() {
        try {
            mDatabase = FirebaseDatabase.getInstance("https://vendora-1b24e-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("Products");
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference("Products");
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        tvTotalCount = findViewById(R.id.tv_total_count);
        tvBadgeCount = findViewById(R.id.tv_badge_count);
        tvEmptyListings = findViewById(R.id.tv_empty_listings);

        btnAddListing = findViewById(R.id.btn_add_listing);
        btnBuyMarketplace = findViewById(R.id.btn_buy_marketplace);
        cbTerms = findViewById(R.id.cb_terms);

        rvMyListings = findViewById(R.id.rv_my_listings);
    }

    private void setupListings() {
        myListingList = new ArrayList<>();

        // Sample initial listings as requested by specification
        myListingList.add(new Product("p1", "Lounge accent chair", "₱2,500", "Negotiable", "Good", "Davao City", "4h ago", R.drawable.ic_chair, false, "Home"));
        myListingList.add(new Product("p2", "Samsung Buds4 Pro", "₱4,800", "₱6,000 new", "Like New", "Davao City", "1d ago", R.drawable.ic_headphones, false, "Electronics"));
        myListingList.add(new Product("p3", "Logitech B100 USB Mouse", "₱350", "₱500 new", "Brand New", "Davao City", "2d ago", R.drawable.ic_cat_electronics, false, "Electronics"));
        myListingList.add(new Product("p4", "ROG Strix Motherboard", "₱8,500", "₱11,000 new", "Like New", "Davao City", "3d ago", R.drawable.ic_cat_electronics, false, "Electronics"));

        adapter = new MyListingsAdapter(myListingList, this);
        rvMyListings.setLayoutManager(new LinearLayoutManager(this));
        rvMyListings.setAdapter(adapter);

        updateCounts();
    }

    private void updateCounts() {
        int count = myListingList.size();
        String formattedCount = String.format(Locale.getDefault(), "%02d", count);
        tvTotalCount.setText(formattedCount);
        tvBadgeCount.setText(String.valueOf(count));

        if (count == 0) {
            tvEmptyListings.setVisibility(View.VISIBLE);
            rvMyListings.setVisibility(View.GONE);
        } else {
            tvEmptyListings.setVisibility(View.GONE);
            rvMyListings.setVisibility(View.VISIBLE);
        }
    }

    private void loadUserListingsFromFirebase() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        final String currentUid = currentUser.getUid();

        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Product> firebaseUserListings = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        Product product = ds.getValue(Product.class);
                        if (product != null && currentUid.equals(product.getSellerId())) {
                            if (product.getImageResId() == 0) {
                                product.setImageResId(R.drawable.ic_headphones);
                            }
                            firebaseUserListings.add(product);
                        }
                    }
                }
                myListingList.clear();
                myListingList.addAll(firebaseUserListings);
                adapter.notifyDataSetChanged();
                updateCounts();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Keep sample data if Firebase query fails
            }
        });
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnAddListing.setOnClickListener(v ->
                startActivity(new Intent(MyListingsActivity.this, CreateListingActivity.class)));

        btnBuyMarketplace.setOnClickListener(v ->
                startActivity(new Intent(MyListingsActivity.this, ExploreActivity.class)));
    }

    @Override
    public void onItemClick(Product product) {
        if (product == null) return;
        Intent intent = new Intent(MyListingsActivity.this, ProductDetailsActivity.class);
        intent.putExtra("product_id", product.getId());
        intent.putExtra("product_name", product.getName());
        intent.putExtra("product_price", product.getPrice());
        intent.putExtra("product_condition", product.getCondition());
        intent.putExtra("product_category", product.getCategory());
        intent.putExtra("product_location", product.getLocation());
        intent.putExtra("product_time", product.getTimeAgo());
        intent.putExtra("product_date", product.getDatePosted());
        intent.putExtra("product_description", product.getDescription());
        intent.putExtra("product_seller_id", product.getSellerId());
        intent.putExtra("product_image_res", product.getImageResId());
        intent.putExtra("is_favorite", product.isFavorite());
        startActivity(intent);
    }

    @Override
    public void onEditClick(Product product, int position) {
        if (product == null) return;
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || TextUtils.isEmpty(product.getSellerId()) || !currentUser.getUid().equals(product.getSellerId())) {
            Toast.makeText(this, "Unauthorized: You can only edit your own products.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(MyListingsActivity.this, CreateListingActivity.class);
        intent.putExtra("is_edit_mode", true);
        intent.putExtra("product_id", product.getId());
        intent.putExtra("product_name", product.getName());
        intent.putExtra("product_price", product.getPrice());
        intent.putExtra("product_condition", product.getCondition());
        intent.putExtra("product_category", product.getCategory());
        intent.putExtra("product_location", product.getLocation());
        intent.putExtra("product_description", product.getDescription());
        intent.putExtra("product_seller_id", product.getSellerId());
        intent.putExtra("product_created_at", product.getCreatedAt());
        intent.putExtra("product_image_key", product.getImageKey());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Product product, int position) {
        if (product == null) return;

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || TextUtils.isEmpty(product.getSellerId()) || !currentUser.getUid().equals(product.getSellerId())) {
            Toast.makeText(this, "Unauthorized: You can only delete your own products.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Product?")
                .setMessage("Are you sure you want to permanently delete this listing?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (product.getId() != null && !product.getId().isEmpty()) {
                        mDatabase.child(product.getId()).removeValue()
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(MyListingsActivity.this, "Product deleted successfully!", Toast.LENGTH_SHORT).show();
                                        if (position >= 0 && position < myListingList.size()) {
                                            myListingList.remove(position);
                                            adapter.notifyItemRemoved(position);
                                            adapter.notifyItemRangeChanged(position, myListingList.size());
                                            updateCounts();
                                        }
                                    } else {
                                        Exception e = task.getException();
                                        String errorMsg = e != null ? e.getMessage() : "Failed to delete product";
                                        Toast.makeText(MyListingsActivity.this, "Failed to delete product: " + errorMsg, Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupBottomNavigation() {
        findViewById(R.id.nav_item_home).setOnClickListener(v -> {
            Intent intent = new Intent(MyListingsActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.nav_item_saved).setOnClickListener(v ->
                startActivity(new Intent(MyListingsActivity.this, FavoritesActivity.class)));

        findViewById(R.id.nav_item_sell).setOnClickListener(v ->
                startActivity(new Intent(MyListingsActivity.this, CreateListingActivity.class)));

        findViewById(R.id.nav_item_inbox).setOnClickListener(v ->
                startActivity(new Intent(MyListingsActivity.this, InboxActivity.class)));

        findViewById(R.id.nav_item_profile).setOnClickListener(v -> {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user != null) {
                Toast.makeText(MyListingsActivity.this, "Profile: " + (user.getDisplayName() != null ? user.getDisplayName() : user.getEmail()), Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(MyListingsActivity.this, LoginActivity.class));
            }
        });
    }
}