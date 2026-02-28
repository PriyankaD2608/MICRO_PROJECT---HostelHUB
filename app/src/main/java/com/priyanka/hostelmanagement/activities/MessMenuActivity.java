package com.priyanka.hostelmanagement.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.priyanka.hostelmanagement.R;
import com.priyanka.hostelmanagement.databinding.ActivityMessMenuBinding;
import com.priyanka.hostelmanagement.models.MessMenu;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MessMenuActivity extends AppCompatActivity {

    private ActivityMessMenuBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String todayDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMessMenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        
        // Use Locale.US to match Admin's date format
        todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        
        String displayDate = new SimpleDateFormat("EEEE, MMM dd", Locale.getDefault()).format(new Date());
        binding.tvMessDate.setText(displayDate);

        setupToolbar();
        loadTodayMenu();
        setupAttendanceListeners();
        loadExistingAttendance();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void loadTodayMenu() {
        db.collection("mess_menu").document(todayDate).addSnapshotListener((documentSnapshot, e) -> {
            if (e != null) return;

            if (documentSnapshot != null && documentSnapshot.exists()) {
                MessMenu menu = documentSnapshot.toObject(MessMenu.class);
                if (menu != null) {
                    binding.tvBreakfastItems.setText(menu.getBreakfast());
                    binding.tvBreakfastTime.setText(menu.getBreakfastTime());
                    binding.tvLunchItems.setText(menu.getLunch());
                    binding.tvLunchTime.setText(menu.getLunchTime());
                    binding.tvDinnerItems.setText(menu.getDinner());
                    binding.tvDinnerTime.setText(menu.getDinnerTime());
                }
            }
        });
    }

    private void loadExistingAttendance() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        String[] meals = {"breakfast", "lunch", "dinner"};
        for (String meal : meals) {
            db.collection("attendance").document(uid + "_" + todayDate + "_" + meal).get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            String status = doc.getString("status");
                            updateButtonUI(meal, "PRESENT".equals(status));
                        }
                    });
        }
    }

    private void setupAttendanceListeners() {
        binding.btnAttendBreakfast.setOnClickListener(v -> markAttendance("breakfast", true));
        binding.btnSkipBreakfast.setOnClickListener(v -> markAttendance("breakfast", false));
        
        binding.btnAttendLunch.setOnClickListener(v -> markAttendance("lunch", true));
        binding.btnSkipLunch.setOnClickListener(v -> markAttendance("lunch", false));
        
        binding.btnAttendDinner.setOnClickListener(v -> markAttendance("dinner", true));
        binding.btnSkipDinner.setOnClickListener(v -> markAttendance("dinner", false));
    }

    private void markAttendance(String mealType, boolean attending) {
        String uid = mAuth.getUid();
        if (uid == null) return;

        // Immediately update UI to lock buttons
        updateButtonUI(mealType, attending);

        Map<String, Object> attendance = new HashMap<>();
        attendance.put("userId", uid);
        attendance.put("date", todayDate);
        attendance.put("meal", mealType);
        attendance.put("status", attending ? "PRESENT" : "ABSENT");

        db.collection("attendance").document(uid + "_" + todayDate + "_" + mealType)
                .set(attendance)
                .addOnSuccessListener(aVoid -> {
                    String msg = attending ? "We'll see you at " + mealType + "!" : "Marked as absent for " + mealType;
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    // If failed, unlock to allow retry
                    reEnableButtons(mealType);
                    Toast.makeText(this, "Failed to update. Try again.", Toast.LENGTH_SHORT).show();
                });
    }

    private void reEnableButtons(String mealType) {
        if (mealType.equals("breakfast")) {
            binding.btnAttendBreakfast.setEnabled(true);
            binding.btnSkipBreakfast.setEnabled(true);
        } else if (mealType.equals("lunch")) {
            binding.btnAttendLunch.setEnabled(true);
            binding.btnSkipLunch.setEnabled(true);
        } else if (mealType.equals("dinner")) {
            binding.btnAttendDinner.setEnabled(true);
            binding.btnSkipDinner.setEnabled(true);
        }
    }

    private void updateButtonUI(String mealType, boolean isAttending) {
        if (mealType.equals("breakfast")) {
            setButtonSelected(binding.btnAttendBreakfast, binding.btnSkipBreakfast, isAttending);
        } else if (mealType.equals("lunch")) {
            setButtonSelected(binding.btnAttendLunch, binding.btnSkipLunch, isAttending);
        } else if (mealType.equals("dinner")) {
            setButtonSelected(binding.btnAttendDinner, binding.btnSkipDinner, isAttending);
        }
    }

    private void setButtonSelected(com.google.android.material.button.MaterialButton btnAttend, 
                                   com.google.android.material.button.MaterialButton btnSkip, 
                                   boolean isAttending) {
        // Lock both buttons so the user cannot change their answer
        btnAttend.setEnabled(false);
        btnSkip.setEnabled(false);

        if (isAttending) {
            // Attendance Marked -> Dark Green
            btnAttend.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#2E7D32")));
            btnAttend.setTextColor(Color.WHITE);
            btnAttend.setIconResource(R.drawable.ic_check);
            btnAttend.setIconTint(android.content.res.ColorStateList.valueOf(Color.WHITE));
            
            // Skip Button -> Outlined Gray (Disabled state)
            btnSkip.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
            btnSkip.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#EEEEEE")));
            btnSkip.setTextColor(Color.parseColor("#BDBDBD")); 
            btnSkip.setIconTint(android.content.res.ColorStateList.valueOf(Color.parseColor("#BDBDBD")));
        } else {
            // Attend Button -> Outlined Gray (Disabled state)
            btnAttend.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#F5F5F5")));
            btnAttend.setTextColor(Color.parseColor("#BDBDBD"));
            btnAttend.setIconResource(0);
            
            // Skip Button -> Dark Red
            btnSkip.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#C62828")));
            btnSkip.setTextColor(Color.WHITE);
            btnSkip.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#C62828")));
            btnSkip.setIconTint(android.content.res.ColorStateList.valueOf(Color.WHITE));
        }
    }
}
