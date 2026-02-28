package com.priyanka.hostelmanagement.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.priyanka.hostelmanagement.adapters.NoticeAdapter;
import com.priyanka.hostelmanagement.databinding.ActivityNoticeHistoryBinding;
import com.priyanka.hostelmanagement.models.Notice;
import java.util.ArrayList;
import java.util.List;

public class NoticeHistoryActivity extends AppCompatActivity {

    private ActivityNoticeHistoryBinding binding;
    private FirebaseFirestore db;
    private NoticeAdapter adapter;
    private List<Notice> noticeList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNoticeHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();

        setupToolbar();
        setupRecyclerView();
        checkUserRoleAndSetupFab();
        loadNotices();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        adapter = new NoticeAdapter(noticeList);
        binding.rvNoticeHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvNoticeHistory.setAdapter(adapter);
    }

    private void checkUserRoleAndSetupFab() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            db.collection("users").document(uid).get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String role = documentSnapshot.getString("role");
                    if ("admin".equalsIgnoreCase(role)) {
                        binding.fabAddNotice.setVisibility(View.VISIBLE);
                        binding.fabAddNotice.setOnClickListener(v -> {
                            startActivity(new Intent(this, AddNoticeActivity.class));
                        });
                    }
                }
            });
        }
    }

    private void loadNotices() {
        binding.progressBar.setVisibility(View.VISIBLE);
        db.collection("notices")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    binding.progressBar.setVisibility(View.GONE);
                    noticeList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Notice notice = doc.toObject(Notice.class);
                        if (notice != null) {
                            noticeList.add(notice);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    
                    if (noticeList.isEmpty()) {
                        binding.tvNoNotices.setVisibility(View.VISIBLE);
                    } else {
                        binding.tvNoNotices.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.tvNoNotices.setText("Error loading notices");
                    binding.tvNoNotices.setVisibility(View.VISIBLE);
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotices(); // Refresh list when returning from AddNoticeActivity
    }
}
