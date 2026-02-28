package com.priyanka.hostelmanagement.activities;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.priyanka.hostelmanagement.databinding.ActivityAddNoticeBinding;
import com.priyanka.hostelmanagement.models.Notice;

public class AddNoticeActivity extends AppCompatActivity {

    private ActivityAddNoticeBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String adminName = "Admin";
    private static final String TAG = "AddNoticeActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddNoticeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        setupToolbar();
        fetchAdminName();

        binding.btnPostNotice.setOnClickListener(v -> postNotice());
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void fetchAdminName() {
        String uid = mAuth.getUid();
        if (uid != null) {
            db.collection("users").document(uid).get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String name = documentSnapshot.getString("name");
                    if (name != null && !name.trim().isEmpty()) {
                        adminName = name;
                        Log.d(TAG, "Admin name fetched: " + adminName);
                    }
                }
            }).addOnFailureListener(e -> {
                Log.e(TAG, "Error fetching admin name", e);
            });
        }
    }

    private void postNotice() {
        String title = binding.etNoticeTitle.getText().toString().trim();
        String content = binding.etNoticeContent.getText().toString().trim();

        if (title.isEmpty()) {
            binding.etNoticeTitle.setError("Title is required");
            return;
        }
        if (content.isEmpty()) {
            binding.etNoticeContent.setError("Content is required");
            return;
        }

        showLoading(true);
        String noticeId = db.collection("notices").document().getId();
        Notice notice = new Notice(noticeId, title, content, adminName);

        Log.d(TAG, "Posting notice to Firestore: " + title);

        db.collection("notices").document(noticeId).set(notice)
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    Log.d(TAG, "Notice posted successfully");
                    Toast.makeText(this, "Notice posted successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Failed to post notice", e);
                    // Show exact error message to help identify permission issues
                    Toast.makeText(this, "Failed: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showLoading(boolean show) {
        binding.layoutLoading.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnPostNotice.setEnabled(!show);
    }
}
