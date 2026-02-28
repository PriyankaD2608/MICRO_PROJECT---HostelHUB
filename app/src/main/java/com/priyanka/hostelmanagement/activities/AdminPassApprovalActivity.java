package com.priyanka.hostelmanagement.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.priyanka.hostelmanagement.adapters.AdminPassApprovalAdapter;
import com.priyanka.hostelmanagement.databinding.ActivityAdminPassApprovalBinding;
import com.priyanka.hostelmanagement.models.Pass;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AdminPassApprovalActivity extends AppCompatActivity {

    private ActivityAdminPassApprovalBinding binding;
    private FirebaseFirestore db;
    private List<Pass> passList = new ArrayList<>();
    private AdminPassApprovalAdapter adapter;
    private boolean isHistoryTab = false;
    private ListenerRegistration passListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminPassApprovalBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();

        setupToolbar();
        setupRecyclerView();
        setupTabs();
        startListeningForPasses();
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
        binding.rvPassRequests.setLayoutManager(new LinearLayoutManager(this));
        updateAdapter();
    }

    private void updateAdapter() {
        adapter = new AdminPassApprovalAdapter(passList, isHistoryTab, new AdminPassApprovalAdapter.OnPassActionListener() {
            @Override
            public void onApprove(Pass pass) {
                updatePassStatus(pass, "APPROVED");
            }

            @Override
            public void onReject(Pass pass) {
                updatePassStatus(pass, "REJECTED");
            }
        });
        binding.rvPassRequests.setAdapter(adapter);
    }

    private void setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isHistoryTab = tab.getPosition() == 1;
                startListeningForPasses(); // Restart listener with new query
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void startListeningForPasses() {
        // Remove existing listener if any
        if (passListener != null) {
            passListener.remove();
        }

        Query query;
        if (isHistoryTab) {
            query = db.collection("passes")
                    .whereIn("status", Arrays.asList("APPROVED", "REJECTED"));
        } else {
            query = db.collection("passes")
                    .whereEqualTo("status", "PENDING");
        }

        // Use addSnapshotListener for real-time updates
        passListener = query.addSnapshotListener((value, error) -> {
            if (error != null) {
                Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            if (value != null) {
                passList.clear();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    Pass pass = doc.toObject(Pass.class);
                    if (pass != null) {
                        passList.add(pass);
                    }
                }
                // Optional: Sort manually here if index is not yet created
                passList.sort((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()));
                updateAdapter();
            }
        });
    }

    private void updatePassStatus(Pass pass, String status) {
        db.collection("passes").document(pass.getPassId())
                .update("status", status)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Pass " + status, Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        if (passListener != null) {
            passListener.remove();
        }
        super.onDestroy();
    }
}
