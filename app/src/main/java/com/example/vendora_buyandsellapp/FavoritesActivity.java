package com.example.vendora_buyandsellapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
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

public class FavoritesActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {

    private View btnBack, btnExploreItems, llEmptyState;
    private EditText etSearch;
    private ImageButton btnFilter;
    private TextView tabAll, tabAvailable, tabSold;

    private RecyclerView rvFavoritesProducts;
    private ProductAdapter productAdapter;

    private List<Product> allSavedProducts;
    private List<Product> filteredSavedProducts;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    private String activeTab = "ALL"; // ALL, AVAILABLE, SOLD

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorites);

        // Window insets handling for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.favorites_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        try {
            mDatabase = FirebaseDatabase.getInstance("https://vendora-1b24e-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        initViews();
        setupTabs();
        setupProducts();
        setupSearchAndFilter();
        setupBottomNavigation();
        loadSavedProductsFromFirebase();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        etSearch = findViewById(R.id.et_search);
        btnFilter = findViewById(R.id.btn_filter);

        tabAll = findViewById(R.id.tab_all);
        tabAvailable = findViewById(R.id.tab_available);
        tabSold = findViewById(R.id.tab_sold);

        llEmptyState = findViewById(R.id.ll_empty_state);
        btnExploreItems = findViewById(R.id.btn_explore_items);
        rvFavoritesProducts = findViewById(R.id.rv_favorites_products);

        btnBack.setOnClickListener(v -> finish());
        btnExploreItems.setOnClickListener(v -> startActivity(new Intent(FavoritesActivity.this, ExploreActivity.class)));
    }

    private void setupTabs() {
        tabAll.setOnClickListener(v -> selectTab("ALL", tabAll));
        tabAvailable.setOnClickListener(v -> selectTab("AVAILABLE", tabAvailable));
        tabSold.setOnClickListener(v -> selectTab("SOLD", tabSold));
    }

    private void selectTab(String tab, TextView selectedTextView) {
        activeTab = tab;
        tabAll.setBackgroundResource(R.drawable.bg_chip_unselected);
        tabAvailable.setBackgroundResource(R.drawable.bg_chip_unselected);
        tabSold.setBackgroundResource(R.drawable.bg_chip_unselected);

        selectedTextView.setBackgroundResource(R.drawable.bg_chip_selected);
        applyFiltersAndSearch();
    }

    private void setupProducts() {
        allSavedProducts = new ArrayList<>();
        filteredSavedProducts = new ArrayList<>();

        productAdapter = new ProductAdapter(filteredSavedProducts, this);
        rvFavoritesProducts.setLayoutManager(new GridLayoutManager(this, 2));
        rvFavoritesProducts.setAdapter(productAdapter);
    }

    private void loadSavedProductsFromFirebase() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            loadSampleSavedProducts();
            return;
        }

        final String uid = currentUser.getUid();

        mDatabase.child("Users").child(uid).child("Favorites")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<String> favIds = new ArrayList<>();
                        if (snapshot.exists() && snapshot.getChildrenCount() > 0) {
                            for (DataSnapshot ds : snapshot.getChildren()) {
                                if (Boolean.TRUE.equals(ds.getValue(Boolean.class))) {
                                    favIds.add(ds.getKey());
                                }
                            }
                        }
                        if (!favIds.isEmpty()) {
                            fetchProductDetailsForIds(favIds);
                        } else {
                            // Try checking fallback root favorites node
                            checkRootFavoritesNode(uid);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        loadSampleSavedProducts();
                    }
                });
    }

    private void checkRootFavoritesNode(String uid) {
        mDatabase.child("favorites").child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<String> favIds = new ArrayList<>();
                        if (snapshot.exists() && snapshot.getChildrenCount() > 0) {
                            for (DataSnapshot ds : snapshot.getChildren()) {
                                if (Boolean.TRUE.equals(ds.getValue(Boolean.class))) {
                                    favIds.add(ds.getKey());
                                }
                            }
                        }
                        if (!favIds.isEmpty()) {
                            fetchProductDetailsForIds(favIds);
                        } else {
                            allSavedProducts.clear();
                            applyFiltersAndSearch();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        allSavedProducts.clear();
                        applyFiltersAndSearch();
                    }
                });
    }

    private void fetchProductDetailsForIds(List<String> favIds) {
        mDatabase.child("Products").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allSavedProducts.clear();
                FirebaseUser currentUser = mAuth.getCurrentUser();
                String currentUid = currentUser != null ? currentUser.getUid() : null;

                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        Product product = ds.getValue(Product.class);
                        if (product != null && favIds.contains(product.getId())) {
                            // Exclude own products if an older favorite record existed
                            if (currentUid != null && !android.text.TextUtils.isEmpty(product.getSellerId())
                                    && currentUid.equals(product.getSellerId())) {
                                mDatabase.child("Users").child(currentUid).child("Favorites").child(product.getId()).removeValue();
                                mDatabase.child("favorites").child(currentUid).child(product.getId()).removeValue();
                                continue;
                            }

                            product.setFavorite(true);
                            if (product.getImageResId() == 0) {
                                product.setImageResId(R.drawable.ic_headphones);
                            }
                            allSavedProducts.add(product);
                        }
                    }
                }
                applyFiltersAndSearch();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadSampleSavedProducts() {
        allSavedProducts.clear();
        // Sample saved items if no live database favorites exist
        Product p1 = new Product("p3", "Nike Air Zoom Pegasus", "₱1,200", "₱2,000 new",
                "Like New", "0.8 km away", "1h ago", R.drawable.ic_cat_sports, true, "Sports");
        allSavedProducts.add(p1);

        applyFiltersAndSearch();
    }

    private void setupSearchAndFilter() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFiltersAndSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnFilter.setOnClickListener(v -> applyFiltersAndSearch());
    }

    private void applyFiltersAndSearch() {
        String query = etSearch.getText().toString().toLowerCase().trim();
        filteredSavedProducts.clear();

        int allCount = allSavedProducts.size();
        int availableCount = 0;
        int soldCount = 0;

        for (Product product : allSavedProducts) {
            boolean isSold = "Sold".equalsIgnoreCase(product.getCondition());
            if (isSold) {
                soldCount++;
            } else {
                availableCount++;
            }

            boolean matchesTab = activeTab.equals("ALL") ||
                    (activeTab.equals("AVAILABLE") && !isSold) ||
                    (activeTab.equals("SOLD") && isSold);

            boolean matchesQuery = query.isEmpty() ||
                    product.getName().toLowerCase().contains(query) ||
                    product.getCondition().toLowerCase().contains(query);

            if (matchesTab && matchesQuery) {
                filteredSavedProducts.add(product);
            }
        }

        // Update tab header counts
        tabAll.setText(String.format(Locale.getDefault(), "All (%02d)", allCount));
        tabAvailable.setText(String.format(Locale.getDefault(), "Available (%02d)", availableCount));
        tabSold.setText(String.format(Locale.getDefault(), "Sold (%02d)", soldCount));

        if (filteredSavedProducts.isEmpty()) {
            llEmptyState.setVisibility(View.VISIBLE);
            rvFavoritesProducts.setVisibility(View.GONE);
        } else {
            llEmptyState.setVisibility(View.GONE);
            rvFavoritesProducts.setVisibility(View.VISIBLE);
        }

        productAdapter.notifyDataSetChanged();
    }

    @Override
    public void onProductClick(Product product) {
        if (product == null) return;
        Intent intent = new Intent(FavoritesActivity.this, ProductDetailsActivity.class);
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
        intent.putExtra("is_favorite", true);
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Product product, int position) {
        allSavedProducts.remove(product);
        applyFiltersAndSearch();

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && product.getId() != null) {
            mDatabase.child("Users").child(user.getUid()).child("Favorites").child(product.getId()).removeValue();
        }

        Toast.makeText(this, "Removed from Favorites", Toast.LENGTH_SHORT).show();
    }

    private void setupBottomNavigation() {
        findViewById(R.id.nav_item_home).setOnClickListener(v -> {
            Intent intent = new Intent(FavoritesActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.nav_item_saved).setOnClickListener(v ->
                Toast.makeText(FavoritesActivity.this, "Favorites", Toast.LENGTH_SHORT).show());

        findViewById(R.id.nav_item_sell).setOnClickListener(v ->
                startActivity(new Intent(FavoritesActivity.this, CreateListingActivity.class)));

        findViewById(R.id.nav_item_inbox).setOnClickListener(v ->
                startActivity(new Intent(FavoritesActivity.this, InboxActivity.class)));

        findViewById(R.id.nav_item_profile).setOnClickListener(v ->
                startActivity(new Intent(FavoritesActivity.this, ProfileActivity.class)));
    }
}