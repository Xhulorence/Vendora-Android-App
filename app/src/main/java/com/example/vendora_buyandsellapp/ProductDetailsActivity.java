package com.example.vendora_buyandsellapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageButton;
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

public class ProductDetailsActivity extends AppCompatActivity {

    private View btnBack;
    private ImageButton ibFavoriteHeader, ibShare;
    private ImageView ivProductImage, ivFavoriteBottomIcon;
    private TextView tvCondition, tvCategory, tvYourListingBadge, tvProductTitle, tvPrice, tvLocation, tvDatePosted, tvDescription, tvFavoriteBottomText;
    private View btnFavoriteBottom, btnContactSeller;
    private View llSellerActions, btnEditListing, btnDeleteListing;

    private String productId, productName, productPrice, productCondition, productCategory, productLocation, productDate, productDescription, sellerId;
    private int imageResId;
    private boolean isFavorite = false;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_details);

        // Window insets handling for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.product_details_main), (v, insets) -> {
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
        readIntentExtras();
        setupListeners();
        loadProductFromFirebase();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        ibFavoriteHeader = findViewById(R.id.ib_favorite_header);
        ibShare = findViewById(R.id.ib_share);

        ivProductImage = findViewById(R.id.iv_product_image);
        tvCondition = findViewById(R.id.tv_condition);
        tvCategory = findViewById(R.id.tv_category);
        tvYourListingBadge = findViewById(R.id.tv_your_listing_badge);
        tvProductTitle = findViewById(R.id.tv_product_title);
        tvPrice = findViewById(R.id.tv_price);
        tvLocation = findViewById(R.id.tv_location);
        tvDatePosted = findViewById(R.id.tv_date_posted);
        tvDescription = findViewById(R.id.tv_description);

        btnFavoriteBottom = findViewById(R.id.btn_favorite_bottom);
        ivFavoriteBottomIcon = findViewById(R.id.iv_favorite_bottom_icon);
        tvFavoriteBottomText = findViewById(R.id.tv_favorite_bottom_text);
        btnContactSeller = findViewById(R.id.btn_contact_seller);

        llSellerActions = findViewById(R.id.ll_seller_actions);
        btnEditListing = findViewById(R.id.btn_edit_listing);
        btnDeleteListing = findViewById(R.id.btn_delete_listing);
    }

    private void readIntentExtras() {
        Intent intent = getIntent();
        if (intent != null) {
            productId = intent.getStringExtra("product_id");
            productName = intent.getStringExtra("product_name");
            productPrice = intent.getStringExtra("product_price");
            productCondition = intent.getStringExtra("product_condition");
            productCategory = intent.getStringExtra("product_category");
            productLocation = intent.getStringExtra("product_location");
            productDate = intent.getStringExtra("product_date");
            productDescription = intent.getStringExtra("product_description");
            sellerId = intent.getStringExtra("product_seller_id");
            imageResId = intent.getIntExtra("product_image_res", R.drawable.ic_headphones);
            isFavorite = intent.getBooleanExtra("is_favorite", false);
        }

        // Populate initial UI with intent data immediately so screen is instant
        updateUI();
    }

    private void updateUI() {
        if (!TextUtils.isEmpty(productName)) tvProductTitle.setText(productName);
        if (!TextUtils.isEmpty(productPrice)) tvPrice.setText(productPrice);
        if (!TextUtils.isEmpty(productCondition)) tvCondition.setText(productCondition);
        if (!TextUtils.isEmpty(productCategory)) tvCategory.setText(productCategory);
        if (!TextUtils.isEmpty(productLocation)) tvLocation.setText(productLocation);
        if (!TextUtils.isEmpty(productDate)) tvDatePosted.setText(productDate);

        tvDescription.setText(!TextUtils.isEmpty(productDescription) ? productDescription : "No description provided.");

        if (imageResId != 0) {
            ivProductImage.setImageResource(imageResId);
        }

        updateFavoriteUI();
        checkSellerOwnership();
    }

    private void checkSellerOwnership() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        boolean isOwner = currentUser != null && !TextUtils.isEmpty(sellerId) && currentUser.getUid().equals(sellerId);

        if (isOwner) {
            ibFavoriteHeader.setVisibility(View.GONE);
            btnFavoriteBottom.setVisibility(View.GONE);
            btnContactSeller.setVisibility(View.GONE);
            btnContactSeller.setEnabled(false);
            btnContactSeller.setOnClickListener(null);
            if (llSellerActions != null) llSellerActions.setVisibility(View.VISIBLE);
            if (tvYourListingBadge != null) tvYourListingBadge.setVisibility(View.VISIBLE);
        } else {
            ibFavoriteHeader.setVisibility(View.VISIBLE);
            btnFavoriteBottom.setVisibility(View.VISIBLE);
            btnContactSeller.setVisibility(View.VISIBLE);
            btnContactSeller.setEnabled(true);
            btnContactSeller.setOnClickListener(v -> {
                String contactMsg = "Contacting seller for " + (productName != null ? productName : "item");
                Toast.makeText(ProductDetailsActivity.this, contactMsg, Toast.LENGTH_SHORT).show();
            });
            if (llSellerActions != null) llSellerActions.setVisibility(View.GONE);
            if (tvYourListingBadge != null) tvYourListingBadge.setVisibility(View.GONE);
        }
    }

    private void updateFavoriteUI() {
        if (isFavorite) {
            ibFavoriteHeader.setImageResource(R.drawable.ic_heart_filled);
            ivFavoriteBottomIcon.setImageResource(R.drawable.ic_heart_filled);
            tvFavoriteBottomText.setText("Saved to Favorites");
        } else {
            ibFavoriteHeader.setImageResource(R.drawable.ic_heart_outline);
            ivFavoriteBottomIcon.setImageResource(R.drawable.ic_heart_outline);
            tvFavoriteBottomText.setText("Add to Favorites");
        }
    }

    private void loadProductFromFirebase() {
        if (TextUtils.isEmpty(productId)) return;

        mDatabase.child(productId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Product product = snapshot.getValue(Product.class);
                    if (product != null) {
                        if (!TextUtils.isEmpty(product.getName())) productName = product.getName();
                        if (!TextUtils.isEmpty(product.getPrice())) productPrice = product.getPrice();
                        if (!TextUtils.isEmpty(product.getCondition())) productCondition = product.getCondition();
                        if (!TextUtils.isEmpty(product.getCategory())) productCategory = product.getCategory();
                        if (!TextUtils.isEmpty(product.getLocation())) productLocation = product.getLocation();
                        if (!TextUtils.isEmpty(product.getDatePosted())) productDate = product.getDatePosted();
                        if (!TextUtils.isEmpty(product.getDescription())) productDescription = product.getDescription();
                        if (!TextUtils.isEmpty(product.getSellerId())) sellerId = product.getSellerId();
                        imageResId = product.getImageResId();
                        isFavorite = product.isFavorite();

                        updateUI();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Keep initial intent data
            }
        });
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        View.OnClickListener toggleFavoriteListener = v -> {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user == null) {
                Toast.makeText(ProductDetailsActivity.this, "Please log in to save favorites.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!TextUtils.isEmpty(sellerId) && user.getUid().equals(sellerId)) {
                Toast.makeText(ProductDetailsActivity.this, "You cannot favorite your own listing.", Toast.LENGTH_SHORT).show();
                return;
            }

            isFavorite = !isFavorite;
            updateFavoriteUI();

            String msg = isFavorite ? "Saved to Favorites" : "Removed from Favorites";
            Toast.makeText(ProductDetailsActivity.this, msg, Toast.LENGTH_SHORT).show();

            if (!TextUtils.isEmpty(productId)) {
                String uid = user.getUid();
                DatabaseReference userFavRef, rootFavRef;
                try {
                    userFavRef = FirebaseDatabase.getInstance("https://vendora-1b24e-default-rtdb.asia-southeast1.firebasedatabase.app")
                            .getReference("Users").child(uid).child("Favorites").child(productId);
                    rootFavRef = FirebaseDatabase.getInstance("https://vendora-1b24e-default-rtdb.asia-southeast1.firebasedatabase.app")
                            .getReference("favorites").child(uid).child(productId);
                } catch (Exception e) {
                    userFavRef = FirebaseDatabase.getInstance().getReference("Users").child(uid).child("Favorites").child(productId);
                    rootFavRef = FirebaseDatabase.getInstance().getReference("favorites").child(uid).child(productId);
                }

                if (isFavorite) {
                    userFavRef.setValue(true);
                    rootFavRef.setValue(true);
                } else {
                    userFavRef.removeValue();
                    rootFavRef.removeValue();
                }
            }
        };

        ibFavoriteHeader.setOnClickListener(toggleFavoriteListener);
        btnFavoriteBottom.setOnClickListener(toggleFavoriteListener);

        ibShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, productName != null ? productName : "Vendora Product");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out " + (productName != null ? productName : "this item") +
                    " on Vendora for " + (productPrice != null ? productPrice : "") + "!\nLocation: " +
                    (productLocation != null ? productLocation : ""));
            startActivity(Intent.createChooser(shareIntent, "Share product via"));
        });

        if (btnEditListing != null) {
            btnEditListing.setOnClickListener(v -> {
                FirebaseUser currentUser = mAuth.getCurrentUser();
                if (currentUser == null || TextUtils.isEmpty(sellerId) || !currentUser.getUid().equals(sellerId)) {
                    Toast.makeText(ProductDetailsActivity.this, "Unauthorized: Only the seller can edit this listing.", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent editIntent = new Intent(ProductDetailsActivity.this, CreateListingActivity.class);
                editIntent.putExtra("is_edit_mode", true);
                editIntent.putExtra("product_id", productId);
                editIntent.putExtra("product_name", productName);
                editIntent.putExtra("product_price", productPrice);
                editIntent.putExtra("product_condition", productCondition);
                editIntent.putExtra("product_category", productCategory);
                editIntent.putExtra("product_location", productLocation);
                editIntent.putExtra("product_description", productDescription);
                editIntent.putExtra("product_seller_id", sellerId);
                startActivity(editIntent);
            });
        }

        if (btnDeleteListing != null) {
            btnDeleteListing.setOnClickListener(v -> {
                FirebaseUser currentUser = mAuth.getCurrentUser();
                if (currentUser == null || TextUtils.isEmpty(sellerId) || !currentUser.getUid().equals(sellerId)) {
                    Toast.makeText(ProductDetailsActivity.this, "Unauthorized: Only the seller can delete this listing.", Toast.LENGTH_SHORT).show();
                    return;
                }

                new AlertDialog.Builder(ProductDetailsActivity.this)
                        .setTitle("Delete Product?")
                        .setMessage("Are you sure you want to permanently delete this listing?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            if (TextUtils.isEmpty(productId)) return;
                            mDatabase.child(productId).removeValue()
                                    .addOnCompleteListener(task -> {
                                        if (task.isSuccessful()) {
                                            Toast.makeText(ProductDetailsActivity.this, "Product deleted successfully!", Toast.LENGTH_LONG).show();
                                            finish();
                                        } else {
                                            Exception e = task.getException();
                                            String err = e != null ? e.getMessage() : "Delete failed";
                                            Toast.makeText(ProductDetailsActivity.this, "Failed to delete product: " + err, Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }
    }
}