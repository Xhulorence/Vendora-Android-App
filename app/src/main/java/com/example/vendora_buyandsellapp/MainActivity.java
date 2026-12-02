package com.example.vendora_buyandsellapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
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
import java.util.List;

public class MainActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryClickListener, ProductAdapter.OnProductClickListener {

    private EditText etSearch;
    private ImageButton btnFilter;
    private View btnNotification;
    private ImageView ivUserAvatar;
    private RecyclerView rvCategories, rvProducts;

    private CategoryAdapter categoryAdapter;
    private ProductAdapter productAdapter;

    private List<Category> categoryList;
    private List<Product> productList;
    private List<Product> filteredProductList;

    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;
    private String selectedCategory = "All Items";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Window Insets handling for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        initDatabaseReference();

        initViews();
        setupCategories();
        setupProducts();
        setupSearchAndFilter();
        setupBottomNavigation();
        loadProductsFromFirebase();
    }

    private void initDatabaseReference() {
        try {
            mDatabase = FirebaseDatabase.getInstance("https://vendora-1b24e-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("Products");
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference("Products");
        }
    }

    private void initViews() {
        etSearch = findViewById(R.id.et_search);
        btnFilter = findViewById(R.id.btn_filter);
        btnNotification = findViewById(R.id.btn_notification);
        ivUserAvatar = findViewById(R.id.iv_user_avatar);

        rvCategories = findViewById(R.id.rv_categories);
        rvProducts = findViewById(R.id.rv_products);

        View searchContainer = findViewById(R.id.ll_search_bar_container);
        View.OnClickListener openExploreListener = v -> {
            Intent intent = new Intent(MainActivity.this, ExploreActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        };

        if (searchContainer != null) {
            searchContainer.setOnClickListener(openExploreListener);
        }
        if (etSearch != null) {
            etSearch.setOnClickListener(openExploreListener);
        }
        btnFilter.setOnClickListener(openExploreListener);

        findViewById(R.id.tv_see_all_categories).setOnClickListener(openExploreListener);
        findViewById(R.id.tv_view_all_products).setOnClickListener(openExploreListener);

        findViewById(R.id.btn_banner_action).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CreateListingActivity.class)));

        btnNotification.setOnClickListener(v ->
                Toast.makeText(MainActivity.this, "No new notifications", Toast.LENGTH_SHORT).show());

        ivUserAvatar.setOnClickListener(v -> {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user != null) {
                Toast.makeText(MainActivity.this, "Logged in as " + (user.getDisplayName() != null ? user.getDisplayName() : user.getEmail()), Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });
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

        // Realistic Sample Products according to design specifications
        productList.add(new Product("p1", "Sony WH-1000XM5", "₱180", "₱240 new",
                "Like new", "1.2 km away", "3h ago", R.drawable.ic_headphones, false, "Electronics"));

        productList.add(new Product("p2", "Lounge accent chair", "₱2,500", "Negotiable",
                "Good condition", "2.5 km away", "4h ago", R.drawable.ic_chair, false, "Home"));

        productList.add(new Product("p3", "Nike Air Zoom Pegasus", "₱1,200", "₱2,000 new",
                "Like new", "0.8 km away", "1h ago", R.drawable.ic_cat_sports, true, "Sports"));

        productList.add(new Product("p4", "Vintage Denim Jacket", "₱850", "₱1,500 new",
                "Good condition", "3.1 km away", "5h ago", R.drawable.ic_cat_fashion, false, "Fashion"));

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

                        // Sync favorite states for authenticated user
                        if (uid != null) {
                            checkUserFavorites(uid);
                        } else {
                            filterProducts();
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
                filterProducts();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                filterProducts();
            }
        });
    }

    private void setupSearchAndFilter() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnFilter.setOnClickListener(v ->
                Toast.makeText(MainActivity.this, "Filter options", Toast.LENGTH_SHORT).show());
    }

    private void filterProducts() {
        String query = etSearch.getText().toString().toLowerCase().trim();
        filteredProductList.clear();

        for (Product product : productList) {
            boolean matchesCategory = selectedCategory.equalsIgnoreCase("All Items") ||
                    product.getCategory().equalsIgnoreCase(selectedCategory);
            boolean matchesQuery = query.isEmpty() ||
                    product.getName().toLowerCase().contains(query) ||
                    product.getCondition().toLowerCase().contains(query);

            if (matchesCategory && matchesQuery) {
                filteredProductList.add(product);
            }
        }
        productAdapter.notifyDataSetChanged();
    }

    @Override
    public void onCategoryClick(Category category) {
        selectedCategory = category.getName();
        filterProducts();
    }

    @Override
    public void onProductClick(Product product) {
        if (product == null) return;
        Intent intent = new Intent(MainActivity.this, ProductDetailsActivity.class);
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
            rvCategories.smoothScrollToPosition(0);
            Toast.makeText(MainActivity.this, "Home", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.nav_item_saved).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, FavoritesActivity.class)));

        findViewById(R.id.nav_item_sell).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CreateListingActivity.class)));

        findViewById(R.id.nav_item_inbox).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, InboxActivity.class)));

        findViewById(R.id.nav_item_profile).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProfileActivity.class)));
    }
}