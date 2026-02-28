package com.priyanka.hostelmanagement.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.priyanka.hostelmanagement.R;
import com.priyanka.hostelmanagement.adapters.NoticeAdapter;
import com.priyanka.hostelmanagement.databinding.ActivityStudentDashboardBinding;
import com.priyanka.hostelmanagement.models.MessMenu;
import com.priyanka.hostelmanagement.models.Notice;
import com.priyanka.hostelmanagement.models.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StudentDashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private ActivityStudentDashboardBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private User currentUser;
    private ActionBarDrawerToggle toggle;
    private List<Notice> noticeList = new ArrayList<>();
    private NoticeAdapter noticeAdapter;
    private long lastNotificationTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }

        toggle = new ActionBarDrawerToggle(this, binding.drawerLayout, binding.toolbar, R.string.open, R.string.close);
        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        binding.navigationView.setNavigationItemSelectedListener(this);

        setupRecyclerView();
        setupClickListeners();
        loadUserData();
        listenForMessUpdates();
        listenForNotices();
    }

    private void setupRecyclerView() {
        noticeAdapter = new NoticeAdapter(noticeList);
        binding.rvNotices.setLayoutManager(new LinearLayoutManager(this));
        binding.rvNotices.setAdapter(noticeAdapter);
    }

    private void setupClickListeners() {
        binding.btnNotificationStudent.setOnClickListener(v -> {
            startActivity(new Intent(this, NoticeHistoryActivity.class));
        });

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;
            if (id == R.id.nav_passes) {
                startActivity(new Intent(this, PassRequestActivity.class));
                return true;
            }
            if (id == R.id.nav_mess) {
                startActivity(new Intent(this, MessMenuActivity.class));
                return true;
            }
            return true;
        });

        binding.cardMessMenu.setOnClickListener(v -> startActivity(new Intent(this, MessMenuActivity.class)));
        binding.cardGatePass.setOnClickListener(v -> startActivity(new Intent(this, PassRequestActivity.class)));

        binding.btnDrawerLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void loadUserData() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();
        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        currentUser = documentSnapshot.toObject(User.class);
                        if (currentUser != null) {
                            if ("admin".equals(currentUser.getRole())) {
                                startActivity(new Intent(this, AdminDashboardActivity.class));
                                finish();
                                return;
                            }
                            updateUIWithUser();
                        }
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error loading profile", Toast.LENGTH_SHORT).show());
    }

    private void listenForMessUpdates() {
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        db.collection("mess_menu").document(todayDate).addSnapshotListener((snapshot, e) -> {
            if (snapshot != null && snapshot.exists()) {
                MessMenu menu = snapshot.toObject(MessMenu.class);
                if (menu != null) {
                    binding.tvTodayMessMenu.setText("Today: " + menu.getLunch());
                }
            }
        });

        db.collection("updates").document("mess_notification").addSnapshotListener((snapshot, e) -> {
            if (snapshot != null && snapshot.exists()) {
                Long lastUpdate = snapshot.getLong("lastUpdate");
                if (lastUpdate != null && lastUpdate > lastNotificationTime) {
                    // Check if update happened within last 3 minutes to avoid old notifications
                    if (System.currentTimeMillis() - lastUpdate < 180000) {
                        String message = snapshot.getString("message");
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        lastNotificationTime = lastUpdate;
                    }
                }
            }
        });
    }

    private void listenForNotices() {
        db.collection("notices")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(5)
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        noticeList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Notice notice = doc.toObject(Notice.class);
                            if (notice != null) {
                                noticeList.add(notice);
                            }
                        }
                        noticeAdapter.notifyDataSetChanged();
                    }
                });
    }

    private void updateUIWithUser() {
        if (currentUser == null) return;

        Calendar c = Calendar.getInstance();
        int timeOfDay = c.get(Calendar.HOUR_OF_DAY);
        String greeting;
        if (timeOfDay < 12) greeting = "Good Morning";
        else if (timeOfDay < 16) greeting = "Good Afternoon";
        else greeting = "Good Evening";

        binding.tvUserName.setText(String.format("%s, %s!", greeting, currentUser.getName()));
        binding.tvUserRoom.setText(String.format("Room %s • Block %s",
                currentUser.getRoomNumber(), currentUser.getBlock()));

        binding.tvDrawerUserName.setText(currentUser.getName());
        binding.tvDrawerUserEmail.setText(mAuth.getCurrentUser().getEmail());
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_drawer_mess) {
            startActivity(new Intent(this, MessMenuActivity.class));
        } else if (id == R.id.nav_drawer_passes) {
            startActivity(new Intent(this, PassRequestActivity.class));
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
