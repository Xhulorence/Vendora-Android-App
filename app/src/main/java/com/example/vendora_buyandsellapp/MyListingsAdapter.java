package com.example.vendora_buyandsellapp;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class MyListingsAdapter extends RecyclerView.Adapter<MyListingsAdapter.MyListingViewHolder> {

    public interface OnListingClickListener {
        void onItemClick(Product product);
        void onEditClick(Product product, int position);
        void onDeleteClick(Product product, int position);
    }

    private final List<Product> listings;
    private final OnListingClickListener listener;

    public MyListingsAdapter(List<Product> listings, OnListingClickListener listener) {
        this.listings = listings;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MyListingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_my_listing, parent, false);
        return new MyListingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyListingViewHolder holder, int position) {
        Product product = listings.get(position);
        holder.tvIndex.setText(String.format(Locale.getDefault(), "ITEM %02d", position + 1));
        holder.tvTitle.setText(product.getName());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(product);
        });

        holder.ibEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(product, position);
        });

        holder.ibDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(product, position);
        });
    }

    @Override
    public int getItemCount() {
        return listings != null ? listings.size() : 0;
    }

    static class MyListingViewHolder extends RecyclerView.ViewHolder {
        TextView tvIndex;
        TextView tvTitle;
        ImageButton ibEdit;
        ImageButton ibDelete;

        public MyListingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIndex = itemView.findViewById(R.id.tv_item_index);
            tvTitle = itemView.findViewById(R.id.tv_item_title);
            ibEdit = itemView.findViewById(R.id.ib_edit_item);
            ibDelete = itemView.findViewById(R.id.ib_delete_item);
        }
    }
}