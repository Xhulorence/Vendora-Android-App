package com.example.vendora_buyandsellapp;

import com.google.firebase.database.Exclude;
import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class Product {
    private String id;
    private String productId;
    private String name;
    private String productName;
    private String sellerId;
    private String sellerName;
    private String price;
    private String originalPrice;
    private String condition;
    private String location;
    private String timeAgo;
    private String datePosted;
    private String description;
    private String imageKey;
    private String status;
    private long createdAt;
    private int imageResId;
    private String imageUrl;
    private boolean isFavorite;
    private String category;

    public Product() {
        // Required empty constructor for Firebase deserialization
    }

    public Product(String id, String name, String price, String originalPrice, String condition,
                   String location, String timeAgo, String datePosted, String description,
                   String sellerId, String sellerName, int imageResId, boolean isFavorite, String category) {
        this.id = id;
        this.productId = id;
        this.name = name;
        this.productName = name;
        this.price = price;
        this.originalPrice = originalPrice;
        this.condition = condition;
        this.location = location;
        this.timeAgo = timeAgo;
        this.datePosted = datePosted;
        this.description = description;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.imageResId = imageResId;
        this.isFavorite = isFavorite;
        this.category = category;
        this.imageKey = ProductImageMapper.getImageKeyForCategory(category);
        this.status = "Available";
        this.createdAt = System.currentTimeMillis();
    }

    public Product(String id, String name, String price, String originalPrice, String condition,
                   String location, String timeAgo, int imageResId, boolean isFavorite, String category) {
        this(id, name, price, originalPrice, condition, location, timeAgo,
             "Posted Dec 01, 2026",
             "Enjoy rich quality with " + name + ". Good condition and great for everyday use.",
             "seller_default_id", "Vendora Seller", imageResId, isFavorite, category);
    }

    public String getId() {
        return id != null ? id : productId;
    }
    public void setId(String id) {
        this.id = id;
        if (this.productId == null) this.productId = id;
    }

    public String getProductId() {
        return productId != null ? productId : id;
    }
    public void setProductId(String productId) {
        this.productId = productId;
        if (this.id == null) this.id = productId;
    }

    public String getName() {
        return name != null ? name : productName;
    }
    public void setName(String name) {
        this.name = name;
        if (this.productName == null) this.productName = name;
    }

    public String getProductName() {
        return productName != null ? productName : name;
    }
    public void setProductName(String productName) {
        this.productName = productName;
        if (this.name == null) this.name = productName;
    }

    public String getSellerId() { return sellerId; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }

    public String getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(String originalPrice) { this.originalPrice = originalPrice; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getTimeAgo() { return timeAgo; }
    public void setTimeAgo(String timeAgo) { this.timeAgo = timeAgo; }

    public String getDatePosted() { return datePosted; }
    public void setDatePosted(String datePosted) { this.datePosted = datePosted; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageKey() { return imageKey; }
    public void setImageKey(String imageKey) { this.imageKey = imageKey; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    @Exclude
    public int getImageResId() {
        if (imageResId != 0) return imageResId;
        return ProductImageMapper.getImageRes(imageKey, category);
    }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}