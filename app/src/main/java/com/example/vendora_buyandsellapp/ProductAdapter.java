package com.example.vendora_buyandsellapp;

import android.graphics.Paint;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onFavoriteClick(Product product, int position);
    }

    private final List<Product> products;
    private final OnProductClickListener listener;

    public ProductAdapter(List<Product> products, OnProductClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText(product.getPrice());

        if (!TextUtils.isEmpty(product.getOriginalPrice())) {
            holder.tvOriginalPrice.setText(product.getOriginalPrice());
            holder.tvOriginalPrice.setPaintFlags(holder.tvOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvOriginalPrice.setVisibility(View.VISIBLE);
        } else {
            holder.tvOriginalPrice.setVisibility(View.GONE);
        }

        holder.tvCondition.setText(product.getCondition());
        holder.tvLocation.setText(product.getLocation());
        holder.tvTimeAgo.setText(product.getTimeAgo());

        if (product.getImageResId() != 0) {
            holder.ivImage.setImageResource(product.getImageResId());
        }

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        boolean isOwner = currentUser != null && !TextUtils.isEmpty(product.getSellerId())
                && currentUser.getUid().equals(product.getSellerId());

        if (isOwner) {
            if (holder.tvYourListingBadge != null) holder.tvYourListingBadge.setVisibility(View.VISIBLE);
            holder.ibFavorite.setVisibility(View.GONE);
        } else {
            if (holder.tvYourListingBadge != null) holder.tvYourListingBadge.setVisibility(View.GONE);
            holder.ibFavorite.setVisibility(View.VISIBLE);
        }

        if (product.isFavorite()) {
            holder.ibFavorite.setImageResource(R.drawable.ic_heart_filled);
        } else {
            holder.ibFavorite.setImageResource(R.drawable.ic_heart_outline);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onProductClick(product);
        });

        holder.ibFavorite.setOnClickListener(v -> {
            if (isOwner) {
                Toast.makeText(v.getContext(), "You cannot favorite your own listing.", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean newFav = !product.isFavorite();
            product.setFavorite(newFav);
            notifyItemChanged(position);
            if (listener != null) listener.onFavoriteClick(product, position);
        });
    }

    @Override
    public int getItemCount() {
        return products != null ? products.size() : 0;
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvCondition;
        TextView tvYourListingBadge;
        ImageButton ibFavorite;
        TextView tvName;
        TextView tvPrice;
        TextView tvOriginalPrice;
        TextView tvLocation;
        TextView tvTimeAgo;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_product_image);
            tvCondition = itemView.findViewById(R.id.tv_condition);
            tvYourListingBadge = itemView.findViewById(R.id.tv_your_listing_badge);
            ibFavorite = itemView.findViewById(R.id.ib_favorite);
            tvName = itemView.findViewById(R.id.tv_product_name);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvOriginalPrice = itemView.findViewById(R.id.tv_original_price);
            tvLocation = itemView.findViewById(R.id.tv_location);
            tvTimeAgo = itemView.findViewById(R.id.tv_time_ago);
        }
    }
}