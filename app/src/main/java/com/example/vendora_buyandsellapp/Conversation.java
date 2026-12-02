package com.example.vendora_buyandsellapp;

public class Conversation {
    private String conversationId;
    private String contactName;
    private String productTitle;
    private String lastMessage;
    private String timestamp;
    private int contactAvatarResId;
    private int productImageResId;
    private boolean isUnread;

    public Conversation() {
        // Empty constructor for Firebase deserialization
    }

    public Conversation(String conversationId, String contactName, String productTitle,
                        String lastMessage, String timestamp, int contactAvatarResId,
                        int productImageResId, boolean isUnread) {
        this.conversationId = conversationId;
        this.contactName = contactName;
        this.productTitle = productTitle;
        this.lastMessage = lastMessage;
        this.timestamp = timestamp;
        this.contactAvatarResId = contactAvatarResId;
        this.productImageResId = productImageResId;
        this.isUnread = isUnread;
    }

    public String getConversationId() { return conversationId; }
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }

    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }

    public String getProductTitle() { return productTitle; }
    public void setProductTitle(String productTitle) { this.productTitle = productTitle; }

    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public int getContactAvatarResId() { return contactAvatarResId; }
    public void setContactAvatarResId(int contactAvatarResId) { this.contactAvatarResId = contactAvatarResId; }

    public int getProductImageResId() { return productImageResId; }
    public void setProductImageResId(int productImageResId) { this.productImageResId = productImageResId; }

    public boolean isUnread() { return isUnread; }
    public void setUnread(boolean unread) { isUnread = unread; }
}