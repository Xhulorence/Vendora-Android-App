package com.example.vendora_buyandsellapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class CreateListingActivity extends AppCompatActivity {

    private static final String TAG = "CreateListingActivity";
    private static final String DB_URL = "https://vendora-1b24e-default-rtdb.asia-southeast1.firebasedatabase.app";

    private View btnBack, btnUploadPhotos, btnSelectCategory, btnSelectCondition;
    private ImageView ivPhotoPreview;
    private EditText etProductTitle, etPrice, etDescription;
    private TextView tvTitleCreatePost, tvCategoryValue, tvConditionValue, tvCharCounter;
    private AppCompatButton btnPostListing;

    private String selectedCategory = "";
    private String selectedCondition = "";

    private boolean isEditMode = false;
    private String editProductId = null;
    private String editSellerId = null;
    private long editCreatedAt = 0;
    private String editImageKey = null;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_listing);

        // Window insets handling for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.create_listing_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        initDatabaseReference();

        initViews();
        setupListeners();
        setupBottomNavigation();
        checkEditModeIntent();
    }

    private void initDatabaseReference() {
        try {
            mDatabase = FirebaseDatabase.getInstance(DB_URL).getReference("Products");
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference("Products");
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        btnUploadPhotos = findViewById(R.id.btn_upload_photos);
        ivPhotoPreview = findViewById(R.id.iv_photo_preview);

        tvTitleCreatePost = findViewById(R.id.tv_title_create_post);
        etProductTitle = findViewById(R.id.et_product_title);
        etDescription = findViewById(R.id.et_description);
        tvCharCounter = findViewById(R.id.tv_char_counter);
        etPrice = findViewById(R.id.et_price);

        btnSelectCategory = findViewById(R.id.btn_select_category);
        tvCategoryValue = findViewById(R.id.tv_category_value);

        btnSelectCondition = findViewById(R.id.btn_select_condition);
        tvConditionValue = findViewById(R.id.tv_condition_value);

        btnPostListing = findViewById(R.id.btn_post_listing);
    }

    private void checkEditModeIntent() {
        Intent intent = getIntent();
        if (intent != null && intent.getBooleanExtra("is_edit_mode", false)) {
            isEditMode = true;
            editProductId = intent.getStringExtra("product_id");
            editSellerId = intent.getStringExtra("product_seller_id");
            editCreatedAt = intent.getLongExtra("product_created_at", System.currentTimeMillis());
            editImageKey = intent.getStringExtra("product_image_key");

            if (tvTitleCreatePost != null) {
                tvTitleCreatePost.setText("Edit Listing");
            }
            if (btnPostListing != null) {
                btnPostListing.setText("Save Changes");
            }

            String title = intent.getStringExtra("product_name");
            String price = intent.getStringExtra("product_price");
            String description = intent.getStringExtra("product_description");
            selectedCategory = intent.getStringExtra("product_category");
            selectedCondition = intent.getStringExtra("product_condition");

            if (!TextUtils.isEmpty(title)) etProductTitle.setText(title);
            if (!TextUtils.isEmpty(description)) etDescription.setText(description);
            if (!TextUtils.isEmpty(price)) {
                String cleanPrice = price.replaceAll("[^0-9.]", "");
                etPrice.setText(cleanPrice);
            }
            if (!TextUtils.isEmpty(selectedCategory)) {
                tvCategoryValue.setText(selectedCategory);
                tvCategoryValue.setTextColor(ContextCompat.getColor(this, R.color.vendora_navy));
                int resId = ProductImageMapper.getImageRes(null, selectedCategory);
                ivPhotoPreview.setImageResource(resId);
            }
            if (!TextUtils.isEmpty(selectedCondition)) {
                tvConditionValue.setText(selectedCondition);
                tvConditionValue.setTextColor(ContextCompat.getColor(this, R.color.vendora_navy));
            }
        }
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnUploadPhotos.setOnClickListener(v ->
                Toast.makeText(this, "Product image is automatically assigned based on category.", Toast.LENGTH_SHORT).show());

        if (etDescription != null && tvCharCounter != null) {
            etDescription.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    int len = s != null ? s.length() : 0;
                    tvCharCounter.setText(String.format(java.util.Locale.getDefault(), "%d/500", len));
                }

                @Override
                public void afterTextChanged(android.text.Editable s) {}
            });
        }

        // Category Selector Dialog
        btnSelectCategory.setOnClickListener(v -> {
            String[] categories = {"Electronics", "Fashion", "Home", "Sports", "Gadgets", "Books", "Accessories", "Others"};
            new AlertDialog.Builder(this)
                    .setTitle("Select Category")
                    .setItems(categories, (dialog, which) -> {
                        selectedCategory = categories[which];
                        tvCategoryValue.setText(selectedCategory);
                        tvCategoryValue.setTextColor(ContextCompat.getColor(this, R.color.vendora_navy));

                        // Automatically update image preview based on category
                        int resId = ProductImageMapper.getImageRes(null, selectedCategory);
                        ivPhotoPreview.setImageResource(resId);
                    })
                    .show();
        });

        // Condition Selector Dialog
        btnSelectCondition.setOnClickListener(v -> {
            String[] conditions = {"Brand New", "Like New", "Good", "Used"};
            new AlertDialog.Builder(this)
                    .setTitle("Select Condition")
                    .setItems(conditions, (dialog, which) -> {
                        selectedCondition = conditions[which];
                        tvConditionValue.setText(selectedCondition);
                        tvConditionValue.setTextColor(ContextCompat.getColor(this, R.color.vendora_navy));
                    })
                    .show();
        });

        // Post Listing Action
        btnPostListing.setOnClickListener(v -> handlePostListing());
    }

    private void handlePostListing() {
        // 1. Check User Authentication
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please log in first to post a listing.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(CreateListingActivity.this, LoginActivity.class));
            return;
        }

        // 2. Validate Form Fields
        String title = etProductTitle.getText().toString().trim();
        String description = etDescription != null ? etDescription.getText().toString().trim() : "";
        String priceInput = etPrice.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etProductTitle.setError("Please enter a product title");
            etProductTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Please enter a product description");
            etDescription.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(selectedCategory)) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(priceInput)) {
            etPrice.setError("Please enter a price");
            etPrice.requestFocus();
            return;
        }

        double numericPrice = 0;
        try {
            numericPrice = Double.parseDouble(priceInput.replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException e) {
            etPrice.setError("Invalid price format");
            etPrice.requestFocus();
            return;
        }

        if (numericPrice <= 0) {
            etPrice.setError("Price must be greater than zero");
            etPrice.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(selectedCondition)) {
            Toast.makeText(this, "Please select a condition", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Check seller ownership if editing
        if (isEditMode) {
            if (TextUtils.isEmpty(editSellerId) || !currentUser.getUid().equals(editSellerId)) {
                Toast.makeText(this, "Unauthorized: You can only edit your own products.", Toast.LENGTH_LONG).show();
                return;
            }
        }

        // 4. Disable button to prevent duplicate submissions
        btnPostListing.setEnabled(false);

        String sellerId = currentUser.getUid();
        String sellerName = currentUser.getDisplayName();
        if (TextUtils.isEmpty(sellerName)) {
            String email = currentUser.getEmail();
            if (!TextUtils.isEmpty(email) && email.contains("@")) {
                sellerName = email.substring(0, email.indexOf("@"));
            } else {
                sellerName = "Vendora Seller";
            }
        }

        String formattedPrice = priceInput.startsWith("₱") ? priceInput : "₱" + priceInput;
        String imageKey = ProductImageMapper.getImageKeyForCategory(selectedCategory);

        if (isEditMode && !TextUtils.isEmpty(editProductId)) {
            // Edit Mode: Partial update using updateChildren()
            Map<String, Object> updates = new HashMap<>();
            updates.put("name", title);
            updates.put("productName", title);
            updates.put("price", formattedPrice);
            updates.put("description", description);
            updates.put("category", selectedCategory);
            updates.put("condition", selectedCondition);
            updates.put("imageKey", imageKey);

            Log.d(TAG, "Updating existing product " + editProductId + " for seller " + sellerId);

            mDatabase.child(editProductId).updateChildren(updates)
                    .addOnCompleteListener(this, task -> {
                        btnPostListing.setEnabled(true);
                        if (task.isSuccessful()) {
                            Log.d(TAG, "Product successfully updated in Firebase: " + editProductId);
                            Toast.makeText(CreateListingActivity.this, "Product updated successfully!", Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Exception e = task.getException();
                            String errorMsg = e != null ? e.getMessage() : "Error updating product";
                            Log.e(TAG, "Failed to update product in Firebase", e);
                            Toast.makeText(CreateListingActivity.this, "Failed to update product: " + errorMsg, Toast.LENGTH_LONG).show();
                        }
                    });
        } else {
            // Create Mode: New product post
            String rawKey = mDatabase.push().getKey();
            if (rawKey == null) {
                rawKey = "product_" + System.currentTimeMillis();
            }
            final String productId = rawKey;

            Product product = new Product();
            product.setId(productId);
            product.setProductId(productId);
            product.setName(title);
            product.setProductName(title);
            product.setPrice(formattedPrice);
            product.setCondition(selectedCondition);
            product.setCategory(selectedCategory);
            product.setLocation("Davao City");
            product.setTimeAgo("Just now");
            product.setDatePosted("Posted Dec 01, 2026");
            product.setDescription(description);
            product.setSellerId(sellerId);
            product.setSellerName(sellerName);
            product.setImageKey(imageKey);
            product.setStatus("Available");
            product.setCreatedAt(System.currentTimeMillis());

            Log.d(TAG, "Posting product " + productId + " for seller " + sellerId + " (" + sellerName + ")");

            mDatabase.child(productId).setValue(product)
                    .addOnCompleteListener(this, task -> {
                        btnPostListing.setEnabled(true);
                        if (task.isSuccessful()) {
                            Log.d(TAG, "Product successfully saved in Firebase: " + productId);
                            Toast.makeText(CreateListingActivity.this, "Product posted successfully!", Toast.LENGTH_LONG).show();

                            // Reset form fields
                            etProductTitle.setText("");
                            if (etDescription != null) etDescription.setText("");
                            etPrice.setText("");
                            tvCategoryValue.setText(R.string.hint_select_category);
                            tvConditionValue.setText(R.string.hint_select_condition);
                            selectedCategory = "";
                            selectedCondition = "";

                            finish();
                        } else {
                            Exception e = task.getException();
                            String errorMsg = e != null ? e.getMessage() : "Error writing to Firebase";
                            Log.e(TAG, "Failed to post listing to Firebase", e);
                            Toast.makeText(CreateListingActivity.this, "Failed to post listing: " + errorMsg, Toast.LENGTH_LONG).show();
                        }
                    });
        }
    }

    private void setupBottomNavigation() {
        findViewById(R.id.nav_item_home).setOnClickListener(v -> {
            Intent intent = new Intent(CreateListingActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.nav_item_saved).setOnClickListener(v ->
                startActivity(new Intent(CreateListingActivity.this, FavoritesActivity.class)));

        findViewById(R.id.nav_item_sell).setOnClickListener(v ->
                Toast.makeText(CreateListingActivity.this, "Create Listing", Toast.LENGTH_SHORT).show());

        findViewById(R.id.nav_item_inbox).setOnClickListener(v ->
                startActivity(new Intent(CreateListingActivity.this, InboxActivity.class)));

        findViewById(R.id.nav_item_profile).setOnClickListener(v ->
                startActivity(new Intent(CreateListingActivity.this, ProfileActivity.class)));
    }
}