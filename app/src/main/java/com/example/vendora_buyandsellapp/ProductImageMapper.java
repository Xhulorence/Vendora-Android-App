package com.example.vendora_buyandsellapp;

import android.text.TextUtils;

public class ProductImageMapper {

    public static final String KEY_ELECTRONICS = "electronics_default";
    public static final String KEY_FASHION = "fashion_default";
    public static final String KEY_GADGETS = "gadgets_default";
    public static final String KEY_HOME = "home_default";
    public static final String KEY_SPORTS = "sports_default";
    public static final String KEY_BOOKS = "books_default";
    public static final String KEY_ACCESSORIES = "accessories_default";
    public static final String KEY_OTHERS = "others_default";

    public static int getImageRes(String imageKey, String category) {
        String key = !TextUtils.isEmpty(imageKey) ? imageKey.toLowerCase() : "";
        String cat = !TextUtils.isEmpty(category) ? category.toLowerCase() : "";

        if (key.contains("electronics") || cat.contains("electronics")) {
            return R.drawable.ic_headphones;
        } else if (key.contains("fashion") || cat.contains("fashion")) {
            return R.drawable.ic_cat_fashion;
        } else if (key.contains("gadgets") || cat.contains("gadgets")) {
            return R.drawable.ic_cat_electronics;
        } else if (key.contains("home") || cat.contains("home")) {
            return R.drawable.ic_chair;
        } else if (key.contains("sports") || cat.contains("sports")) {
            return R.drawable.ic_cat_sports;
        } else if (key.contains("books") || cat.contains("books")) {
            return R.drawable.ic_book;
        } else if (key.contains("accessories") || cat.contains("accessories")) {
            return R.drawable.ic_accessories;
        }

        return R.drawable.ic_headphones;
    }

    public static String getImageKeyForCategory(String category) {
        if (TextUtils.isEmpty(category)) return KEY_OTHERS;

        String cat = category.toLowerCase().trim();
        if (cat.contains("electronics")) return KEY_ELECTRONICS;
        if (cat.contains("fashion")) return KEY_FASHION;
        if (cat.contains("gadget")) return KEY_GADGETS;
        if (cat.contains("home")) return KEY_HOME;
        if (cat.contains("sports")) return KEY_SPORTS;
        if (cat.contains("book")) return KEY_BOOKS;
        if (cat.contains("accessories")) return KEY_ACCESSORIES;

        return KEY_OTHERS;
    }
}