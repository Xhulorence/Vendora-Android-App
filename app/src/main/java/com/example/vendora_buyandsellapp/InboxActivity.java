package com.example.vendora_buyandsellapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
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
import java.util.Locale;

public class InboxActivity extends AppCompatActivity implements ConversationAdapter.OnConversationClickListener {

    private EditText etSearch;
    private TextView tabAll, tabUnread;
    private View llEmptyState, btnExploreItems;

    private RecyclerView rvConversations;
    private ConversationAdapter adapter;

    private List<Conversation> allConversations;
    private List<Conversation> filteredConversations;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    private String activeTab = "ALL"; // ALL or UNREAD

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inbox);

        // Window insets handling for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.inbox_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference("conversations");

        initViews();
        setupTabs();
        setupConversations();
        setupSearch();
        setupBottomNavigation();
        loadConversationsFromFirebase();
    }

    private void initViews() {
        etSearch = findViewById(R.id.et_search);

        tabAll = findViewById(R.id.tab_all);
        tabUnread = findViewById(R.id.tab_unread);

        llEmptyState = findViewById(R.id.ll_empty_state);
        btnExploreItems = findViewById(R.id.btn_explore_items);
        rvConversations = findViewById(R.id.rv_conversations);

        btnExploreItems.setOnClickListener(v ->
                startActivity(new Intent(InboxActivity.this, ExploreActivity.class)));
    }

    private void setupTabs() {
        tabAll.setOnClickListener(v -> selectTab("ALL", tabAll));
        tabUnread.setOnClickListener(v -> selectTab("UNREAD", tabUnread));
    }

    private void selectTab(String tab, TextView selectedTextView) {
        activeTab = tab;
        tabAll.setBackgroundResource(R.drawable.bg_chip_unselected);
        tabUnread.setBackgroundResource(R.drawable.bg_chip_unselected);

        selectedTextView.setBackgroundResource(R.drawable.bg_chip_selected);
        applyFiltersAndSearch();
    }

    private void setupConversations() {
        allConversations = new ArrayList<>();
        filteredConversations = new ArrayList<>();

        // Sample conversations matching prompt specification
        allConversations.add(new Conversation("c1", "Maria Santos", "Wireless Headphones",
                "Is this item still available?", "10:30 AM", R.drawable.ic_avatar_placeholder, R.drawable.ic_headphones, true));

        allConversations.add(new Conversation("c2", "John Dela Cruz", "Lounge Accent Chair",
                "Thank you! I'll message you again.", "Yesterday", R.drawable.ic_avatar_placeholder, R.drawable.ic_chair, false));

        allConversations.add(new Conversation("c3", "Angela Reyes", "Samsung Buds",
                "Can I ask for more pictures?", "Yesterday", R.drawable.ic_avatar_placeholder, R.drawable.ic_headphones, true));

        filteredConversations.addAll(allConversations);

        adapter = new ConversationAdapter(filteredConversations, this);
        rvConversations.setLayoutManager(new LinearLayoutManager(this));
        rvConversations.setAdapter(adapter);

        applyFiltersAndSearch();
    }

    private void loadConversationsFromFirebase() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists() && snapshot.getChildrenCount() > 0) {
                    List<Conversation> fbConversations = new ArrayList<>();
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        Conversation conv = ds.getValue(Conversation.class);
                        if (conv != null) {
                            fbConversations.add(conv);
                        }
                    }
                    if (!fbConversations.isEmpty()) {
                        allConversations.clear();
                        allConversations.addAll(fbConversations);
                        applyFiltersAndSearch();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Keep sample data if Firebase query fails
            }
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFiltersAndSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void applyFiltersAndSearch() {
        String query = etSearch.getText().toString().toLowerCase().trim();
        filteredConversations.clear();

        int unreadCount = 0;
        for (Conversation conv : allConversations) {
            if (conv.isUnread()) {
                unreadCount++;
            }

            boolean matchesTab = activeTab.equals("ALL") || (activeTab.equals("UNREAD") && conv.isUnread());
            boolean matchesQuery = query.isEmpty() ||
                    conv.getContactName().toLowerCase().contains(query) ||
                    (conv.getProductTitle() != null && conv.getProductTitle().toLowerCase().contains(query)) ||
                    conv.getLastMessage().toLowerCase().contains(query);

            if (matchesTab && matchesQuery) {
                filteredConversations.add(conv);
            }
        }

        tabUnread.setText(String.format(Locale.getDefault(), "Unread (%d)", unreadCount));

        if (filteredConversations.isEmpty()) {
            llEmptyState.setVisibility(View.VISIBLE);
            rvConversations.setVisibility(View.GONE);
        } else {
            llEmptyState.setVisibility(View.GONE);
            rvConversations.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
    }

    @Override
    public void onConversationClick(Conversation conversation) {
        if (conversation == null) return;
        conversation.setUnread(false);
        applyFiltersAndSearch();
        Toast.makeText(this, "Opening conversation with " + conversation.getContactName(), Toast.LENGTH_SHORT).show();
    }

    private void setupBottomNavigation() {
        findViewById(R.id.nav_item_home).setOnClickListener(v -> {
            Intent intent = new Intent(InboxActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.nav_item_saved).setOnClickListener(v ->
                startActivity(new Intent(InboxActivity.this, FavoritesActivity.class)));

        findViewById(R.id.nav_item_sell).setOnClickListener(v ->
                startActivity(new Intent(InboxActivity.this, CreateListingActivity.class)));

        findViewById(R.id.nav_item_inbox).setOnClickListener(v ->
                Toast.makeText(InboxActivity.this, "Inbox", Toast.LENGTH_SHORT).show());

        findViewById(R.id.nav_item_profile).setOnClickListener(v ->
                startActivity(new Intent(InboxActivity.this, ProfileActivity.class)));
    }
}