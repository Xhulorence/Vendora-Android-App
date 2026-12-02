package com.example.vendora_buyandsellapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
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
import java.util.Collections;
import java.util.List;

public class ExploreActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryClickListener, ProductAdapter.OnProductClickListener {

    private EditText etSearch;
    private ImageButton btnFilter;
    private View btnBack;
    private TextView tvClearAll, tvPriceRangeValue, tvSortByValue, tvNoResults;
    private View btnPriceRange, btnSortBy, btnShowResults;
    private TextView btnPresetPrice;

    private TextView chipAll, chipLikeNew, chipGood, chipUsed;

    private RecyclerView rvCategories, rvProducts;
    private CategoryAdapter categoryAdapter;
    private ProductAdapter productAdapter;

    private List<Category> categoryList;
    private List<Product> productList;
    private List<Product> filteredProductList;

    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;

    // Filter state variables
    private String selectedCategory = "All Items";
    private String selectedCondition = "All";
    private int minPrice = 0;
    private int maxPrice = Integer.MAX_VALUE;
    private String selectedSort = "Most Relevant";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_explore);

        // Window insets handling for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.explore_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        try {
            mDatabase = FirebaseDatabase.getInstance("https://vendora-1b24e-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("Products");
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference("Products");
        }

        initViews();
        setupCategories();
        setupProducts();
        setupConditionChips();
        setupFilterActions();
        setupBottomNavigation();
        loadProductsFromFirebase();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        etSearch = findViewById(R.id.et_search);
        btnFilter = findViewById(R.id.btn_filter);
        tvClearAll = findViewById(R.id.tv_clear_all);

        btnPriceRange = findViewById(R.id.btn_price_range);
        tvPriceRangeValue = findViewById(R.id.tv_price_range_value);
        btnPresetPrice = findViewById(R.id.btn_preset_price);

        chipAll = findViewById(R.id.chip_condition_all);
        chipLikeNew = findViewById(R.id.chip_condition_like_new);
        chipGood = findViewById(R.id.chip_condition_good);
        chipUsed = findViewById(R.id.chip_condition_used);

        btnSortBy = findViewById(R.id.btn_sort_by);
        tvSortByValue = findViewById(R.id.tv_sort_by_value);

        btnShowResults = findViewById(R.id.btn_show_results);
        tvNoResults = findViewById(R.id.tv_no_results);

        rvCategories = findViewById(R.id.rv_categories);
        rvProducts = findViewById(R.id.rv_explore_products);

        btnBack.setOnClickListener(v -> finish());

        // Focus search input or set initial query
        String initialQuery = getIntent().getStringExtra("search_query");
        if (initialQuery != null && !initialQuery.isEmpty()) {
            etSearch.setText(initialQuery);
            etSearch.setSelection(initialQuery.length());
        } else {
            etSearch.requestFocus();
        }
    }

    private void setupCategories() {
        categoryList = new ArrayList<>();
        categoryList.add(new Category("1", "All Items", R.drawable.ic_cat_all, true));
        categoryList.add(new Category("2", "Electronics", R.drawable.ic_cat_electronics, false));
        categoryList.add(new Category("3", "Fashion", R.drawable.ic_cat_fashion, false));
        categoryList.add(new Category("4", "Home", R.drawable.ic_cat_home, false));
        categoryList.add(new Category("5", "Sports", R.drawable.ic_cat_sports, false));

        categoryAdapter = new CategoryAdapter(categoryList, this);
        rvCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCategories.setAdapter(categoryAdapter);
    }

    private void setupProducts() {
        productList = new ArrayList<>();
        filteredProductList = new ArrayList<>();

        // Realistic Sample Products
        productList.add(new Product("p1", "Sony WH-1000XM5", "₱180", "₱240 new",
                "Like New", "1.2 km away", "3h ago", R.drawable.ic_headphones, false, "Electronics"));

        productList.add(new Product("p2", "Lounge accent chair", "₱2,500", "Negotiable",
                "Good", "2.5 km away", "4h ago", R.drawable.ic_chair, false, "Home"));

        productList.add(new Product("p3", "Nike Air Zoom Pegasus", "₱1,200", "₱2,000 new",
                "Like New", "0.8 km away", "1h ago", R.drawable.ic_cat_sports, true, "Sports"));

        productList.add(new Product("p4", "Vintage Denim Jacket", "₱850", "₱1,500 new",
                "Used", "3.1 km away", "5h ago", R.drawable.ic_cat_fashion, false, "Fashion"));

        filteredProductList.addAll(productList);

        productAdapter = new ProductAdapter(filteredProductList, this);
        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        rvProducts.setAdapter(productAdapter);
    }

    private void loadProductsFromFirebase() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        final String uid = currentUser != null ? currentUser.getUid() : null;

        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists() && snapshot.getChildrenCount() > 0) {
                    List<Product> firebaseProducts = new ArrayList<>();
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        Product product = dataSnapshot.getValue(Product.class);
                        if (product != null) {
                            if (product.getImageResId() == 0) {
                                product.setImageResId(R.drawable.ic_headphones);
                            }
                            firebaseProducts.add(product);
                        }
                    }
                    if (!firebaseProducts.isEmpty()) {
                        productList.clear();
                        productList.addAll(firebaseProducts);

                        if (uid != null) {
                            checkUserFavorites(uid);
                        } else {
                            applyFilters();
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Keep sample data if Firebase call fails
            }
        });
    }

    private void checkUserFavorites(String uid) {
        DatabaseReference favRef = FirebaseDatabase.getInstance("https://vendora-1b24e-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("Users").child(uid).child("Favorites");

        favRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<String> favIds = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        if (Boolean.TRUE.equals(ds.getValue(Boolean.class))) {
                            favIds.add(ds.getKey());
                        }
                    }
                }
                for (Product p : productList) {
                    p.setFavorite(favIds.contains(p.getId()));
                }
                applyFilters();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                applyFilters();
            }
        });
    }

    private void setupConditionChips() {
        chipAll.setOnClickListener(v -> selectCondition("All", chipAll));
        chipLikeNew.setOnClickListener(v -> selectCondition("Like New", chipLikeNew));
        chipGood.setOnClickListener(v -> selectCondition("Good", chipGood));
        chipUsed.setOnClickListener(v -> selectCondition("Used", chipUsed));
    }

    private void selectCondition(String condition, TextView selectedChip) {
        selectedCondition = condition;
        chipAll.setBackgroundResource(R.drawable.bg_chip_unselected);
        chipLikeNew.setBackgroundResource(R.drawable.bg_chip_unselected);
        chipGood.setBackgroundResource(R.drawable.bg_chip_unselected);
        chipUsed.setBackgroundResource(R.drawable.bg_chip_unselected);

        selectedChip.setBackgroundResource(R.drawable.bg_chip_selected);
    }

    private void setupFilterActions() {
        // Price Range Picker Dialog
        View.OnClickListener priceClickListener = v -> {
            String[] priceOptions = {"All Prices", "₱0 – ₱500", "₱500 – ₱1,500", "₱1,500 – ₱5,000", "₱5,000+"};
            new AlertDialog.Builder(this)
                    .setTitle("Select Price Range")
                    .setItems(priceOptions, (dialog, which) -> {
                        tvPriceRangeValue.setText(priceOptions[which]);
                        switch (which) {
                            case 0: minPrice = 0; maxPrice = Integer.MAX_VALUE; break;
                            case 1: minPrice = 0; maxPrice = 500; break;
                            case 2: minPrice = 500; maxPrice = 1500; break;
                            case 3: minPrice = 1500; maxPrice = 5000; break;
                            case 4: minPrice = 5000; maxPrice = Integer.MAX_VALUE; break;
                        }
                    })
                    .show();
        };

        btnPriceRange.setOnClickListener(priceClickListener);
        btnPresetPrice.setOnClickListener(priceClickListener);

        // Sort By Dialog
        btnSortBy.setOnClickListener(v -> {
            String[] sortOptions = {"Most Relevant", "Newest First", "Price: Low to High", "Price: High to Low"};
            new AlertDialog.Builder(this)
                    .setTitle("Sort By")
                    .setItems(sortOptions, (dialog, which) -> {
                        selectedSort = sortOptions[which];
                        tvSortByValue.setText(selectedSort);
                    })
                    .show();
        });

        // Clear All Action
        tvClearAll.setOnClickListener(v -> {
            etSearch.setText("");
            selectedCategory = "All Items";
            selectedCondition = "All";
            minPrice = 0;
            maxPrice = Integer.MAX_VALUE;
            selectedSort = "Most Relevant";

            tvPriceRangeValue.setText(R.string.hint_select_price_range);
            tvSortByValue.setText(R.string.sort_most_relevant);
            selectCondition("All", chipAll);

            for (Category cat : categoryList) {
                cat.setSelected(cat.getName().equals("All Items"));
            }
            categoryAdapter.notifyDataSetChanged();
            applyFilters();
            Toast.makeText(this, "Filters reset", Toast.LENGTH_SHORT).show();
        });

        // Show Results Button
        btnShowResults.setOnClickListener(v -> {
            applyFilters();
            Toast.makeText(this, "Showing " + filteredProductList.size() + " results", Toast.LENGTH_SHORT).show();
        });

        // Search text change listener
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnFilter.setOnClickListener(v -> applyFilters());
    }

    private void applyFilters() {
        String query = etSearch.getText().toString().toLowerCase().trim();
        filteredProductList.clear();

        for (Product product : productList) {
            boolean matchesCategory = selectedCategory.equalsIgnoreCase("All Items") ||
                    product.getCategory().equalsIgnoreCase(selectedCategory);

            boolean matchesCondition = selectedCondition.equalsIgnoreCase("All") ||
                    product.getCondition().equalsIgnoreCase(selectedCondition);

            boolean matchesQuery = query.isEmpty() ||
                    product.getName().toLowerCase().contains(query) ||
                    product.getCondition().toLowerCase().contains(query);

            int numericPrice = parsePrice(product.getPrice());
            boolean matchesPrice = numericPrice >= minPrice && numericPrice <= maxPrice;

            if (matchesCategory && matchesCondition && matchesQuery && matchesPrice) {
                filteredProductList.add(product);
            }
        }

        // Apply Sorting
        if (selectedSort.equals("Price: Low to High")) {
            Collections.sort(filteredProductList, (p1, p2) -> Integer.compare(parsePrice(p1.getPrice()), parsePrice(p2.getPrice())));
        } else if (selectedSort.equals("Price: High to Low")) {
            Collections.sort(filteredProductList, (p1, p2) -> Integer.compare(parsePrice(p2.getPrice()), parsePrice(p1.getPrice())));
        }

        if (filteredProductList.isEmpty()) {
            tvNoResults.setVisibility(View.VISIBLE);
            rvProducts.setVisibility(View.GONE);
        } else {
            tvNoResults.setVisibility(View.GONE);
            rvProducts.setVisibility(View.VISIBLE);
        }

        productAdapter.notifyDataSetChanged();
    }

    private int parsePrice(String priceStr) {
        if (priceStr == null) return 0;
        String clean = priceStr.replaceAll("[^0-9]", "");
        if (clean.isEmpty()) return 0;
        try {
            return Integer.parseInt(clean);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public void onCategoryClick(Category category) {
        selectedCategory = category.getName();
        applyFilters();
    }

    @Override
    public void onProductClick(Product product) {
        if (product == null) return;
        Intent intent = new Intent(ExploreActivity.this, ProductDetailsActivity.class);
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
    public void onFavoriteClick(Product product, int position) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Please log in to save favorites.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (product == null || TextUtils.isEmpty(product.getId())) return;

        if (!TextUtils.isEmpty(product.getSellerId()) && user.getUid().equals(product.getSellerId())) {
            Toast.makeText(this, "You cannot favorite your own listing.", Toast.LENGTH_SHORT).show();
            product.setFavorite(false);
            if (position >= 0 && position < filteredProductList.size()) {
                productAdapter.notifyItemChanged(position);
            }
            return;
        }

        boolean newFav = product.isFavorite();
        String uid = user.getUid();
        String pid = product.getId();

        DatabaseReference rootDb = FirebaseDatabase.getInstance("https://vendora-1b24e-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();
        DatabaseReference userFavRef = rootDb.child("Users").child(uid).child("Favorites").child(pid);
        DatabaseReference rootFavRef = rootDb.child("favorites").child(uid).child(pid);

        if (newFav) {
            userFavRef.setValue(true);
            rootFavRef.setValue(true);
            Toast.makeText(this, "Saved to Favorites", Toast.LENGTH_SHORT).show();
        } else {
            userFavRef.removeValue();
            rootFavRef.removeValue();
            Toast.makeText(this, "Removed from Favorites", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBottomNavigation() {
        findViewById(R.id.nav_item_home).setOnClickListener(v -> {
            Intent intent = new Intent(ExploreActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.nav_item_saved).setOnClickListener(v ->
                startActivity(new Intent(ExploreActivity.this, FavoritesActivity.class)));

        findViewById(R.id.nav_item_sell).setOnClickListener(v ->
                startActivity(new Intent(ExploreActivity.this, CreateListingActivity.class)));

        findViewById(R.id.nav_item_inbox).setOnClickListener(v ->
                startActivity(new Intent(ExploreActivity.this, InboxActivity.class)));

        findViewById(R.id.nav_item_profile).setOnClickListener(v ->
                startActivity(new Intent(ExploreActivity.this, ProfileActivity.class)));
    }
}