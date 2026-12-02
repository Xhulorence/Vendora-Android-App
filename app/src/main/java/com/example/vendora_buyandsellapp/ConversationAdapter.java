package com.example.vendora_buyandsellapp;

import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder> {

    public interface OnConversationClickListener {
        void onConversationClick(Conversation conversation);
    }

    private final List<Conversation> conversations;
    private final OnConversationClickListener listener;

    public ConversationAdapter(List<Conversation> conversations, OnConversationClickListener listener) {
        this.conversations = conversations;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_conversation, parent, false);
        return new ConversationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConversationViewHolder holder, int position) {
        Conversation conversation = conversations.get(position);
        holder.tvContactName.setText(conversation.getContactName());
        holder.tvLastMessage.setText(conversation.getLastMessage());
        holder.tvTime.setText(conversation.getTimestamp());

        if (!TextUtils.isEmpty(conversation.getProductTitle())) {
            holder.tvProductRef.setText(conversation.getProductTitle());
            holder.tvProductRef.setVisibility(View.VISIBLE);
        } else {
            holder.tvProductRef.setVisibility(View.GONE);
        }

        if (conversation.getContactAvatarResId() != 0) {
            holder.ivAvatar.setImageResource(conversation.getContactAvatarResId());
        } else {
            holder.ivAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
        }

        if (conversation.isUnread()) {
            holder.ivUnreadDot.setVisibility(View.VISIBLE);
            holder.tvLastMessage.setTypeface(null, Typeface.BOLD);
            holder.tvLastMessage.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.vendora_navy));
        } else {
            holder.ivUnreadDot.setVisibility(View.GONE);
            holder.tvLastMessage.setTypeface(null, Typeface.NORMAL);
            holder.tvLastMessage.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.vendora_gray_text));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onConversationClick(conversation);
        });
    }

    @Override
    public int getItemCount() {
        return conversations != null ? conversations.size() : 0;
    }

    static class ConversationViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar, ivUnreadDot;
        TextView tvContactName, tvProductRef, tvLastMessage, tvTime;

        public ConversationViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.iv_contact_avatar);
            ivUnreadDot = itemView.findViewById(R.id.iv_unread_dot);
            tvContactName = itemView.findViewById(R.id.tv_contact_name);
            tvProductRef = itemView.findViewById(R.id.tv_product_ref);
            tvLastMessage = itemView.findViewById(R.id.tv_last_message);
            tvTime = itemView.findViewById(R.id.tv_message_time);
        }
    }
}