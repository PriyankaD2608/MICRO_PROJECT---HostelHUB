package com.priyanka.hostelmanagement.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.priyanka.hostelmanagement.R;
import com.priyanka.hostelmanagement.databinding.ActivityAdminDashboardBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminDashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private ActivityAdminDashboardBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private ActionBarDrawerToggle toggle;
    private static final String TAG = "AdminDashboard";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setupToolbar();
        setupClickListeners();
        
        // Start listening for data
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        loadAttendanceCounts(today);
        listenForPassRequests();
        
        Toast.makeText(this, "Dashboard sync active for: " + today, Toast.LENGTH_SHORT).show();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        toggle = new ActionBarDrawerToggle(this, binding.drawerLayout, binding.toolbar, R.string.open, R.string.close);
        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        binding.navigationView.setNavigationItemSelectedListener(this);
    }

    private void setupClickListeners() {
        binding.btnNotificationAdmin.setOnClickListener(v -> startActivity(new Intent(this, NoticeHistoryActivity.class)));
        binding.btnPassNotifications.setOnClickListener(v -> {
            binding.badgePassRequest.setVisibility(View.GONE);
            startActivity(new Intent(this, AdminPassApprovalActivity.class));
        });
        binding.btnApprovePass.setOnClickListener(v -> startActivity(new Intent(this, AdminPassApprovalActivity.class)));
        binding.btnUpdateMess.setOnClickListener(v -> startActivity(new Intent(this, UpdateMessMenuActivity.class)));
        binding.btnAddNotice.setOnClickListener(v -> startActivity(new Intent(this, AddNoticeActivity.class)));
        binding.btnManageRooms.setOnClickListener(v -> startActivity(new Intent(this, RoomManagementActivity.class)));
    }

    private void loadAttendanceCounts(String date) {
        // Breakfast
        db.collection("attendance")
                .whereEqualTo("date", date)
                .whereEqualTo("meal", "breakfast")
                .whereEqualTo("status", "PRESENT")
                .addSnapshotListener((value, error) -> {
                    if (value != null) binding.tvBreakfastCount.setText(String.valueOf(value.size()));
                });

        // Lunch
        db.collection("attendance")
                .whereEqualTo("date", date)
                .whereEqualTo("meal", "lunch")
                .whereEqualTo("status", "PRESENT")
                .addSnapshotListener((value, error) -> {
                    if (value != null) binding.tvLunchCount.setText(String.valueOf(value.size()));
                });

        // Dinner
        db.collection("attendance")
                .whereEqualTo("date", date)
                .whereEqualTo("meal", "dinner")
                .whereEqualTo("status", "PRESENT")
                .addSnapshotListener((value, error) -> {
                    if (value != null) binding.tvDinnerCount.setText(String.valueOf(value.size()));
                });
    }

    private void listenForPassRequests() {
        db.collection("updates").document("pass_notification").addSnapshotListener((snapshot, e) -> {
            if (snapshot != null && snapshot.exists()) {
                Long lastUpdate = snapshot.getLong("lastUpdate");
                if (lastUpdate != null && (System.currentTimeMillis() - lastUpdate < 60000)) {
                    binding.badgePassRequest.setVisibility(View.VISIBLE);
                }
            }
        });

        db.collection("passes").whereEqualTo("status", "PENDING").addSnapshotListener((value, error) -> {
            if (value != null) {
                binding.tvPendingPassesCount.setText(String.valueOf(value.size()));
            }
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.nav_admin_logout) {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
}
