package com.priyanka.hostelmanagement.activities;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.priyanka.hostelmanagement.databinding.ActivityUpdateMessMenuBinding;
import com.priyanka.hostelmanagement.models.MessMenu;
import com.priyanka.hostelmanagement.models.Notice;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class UpdateMessMenuActivity extends AppCompatActivity {

    private ActivityUpdateMessMenuBinding binding;
    private FirebaseFirestore db;
    private String todayDate;
    private String adminName = "Admin";
    private static final String TAG = "UpdateMessMenu";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUpdateMessMenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        
        // Strictly use Locale.US to match dashboard and student views
        todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        
        binding.tvTodayDate.setText("Updating for: " + todayDate);

        setupToolbar();
        loadCurrentMenu();
        fetchAdminName();

        binding.btnUpdateMenu.setOnClickListener(v -> updateMenu());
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
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            db.collection("users").document(uid).get().addOnSuccessListener(doc -> {
                if (doc.exists() && doc.getString("name") != null) {
                    adminName = doc.getString("name");
                }
            });
        }
    }

    private void loadCurrentMenu() {
        showLoading(true);
        db.collection("mess_menu").document(todayDate).get()
                .addOnSuccessListener(documentSnapshot -> {
                    showLoading(false);
                    if (documentSnapshot.exists()) {
                        MessMenu menu = documentSnapshot.toObject(MessMenu.class);
                        if (menu != null) {
                            binding.etBreakfast.setText(menu.getBreakfast());
                            binding.etBreakfastTime.setText(menu.getBreakfastTime());
                            binding.etLunch.setText(menu.getLunch());
                            binding.etLunchTime.setText(menu.getLunchTime());
                            binding.etSnacks.setText(menu.getSnacks());
                            binding.etSnacksTime.setText(menu.getSnacksTime());
                            binding.etDinner.setText(menu.getDinner());
                            binding.etDinnerTime.setText(menu.getDinnerTime());
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Load Menu Error", e);
                    // Show the ACTUAL error message (e.g. Permission Denied)
                    Toast.makeText(this, "Error: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void updateMenu() {
        String breakfast = binding.etBreakfast.getText().toString().trim();
        String lunch = binding.etLunch.getText().toString().trim();
        String dinner = binding.etDinner.getText().toString().trim();

        if (breakfast.isEmpty() || lunch.isEmpty() || dinner.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);
        MessMenu menu = new MessMenu(todayDate, breakfast, binding.etBreakfastTime.getText().toString(),
                lunch, binding.etLunchTime.getText().toString(),
                binding.etSnacks.getText().toString(), binding.etSnacksTime.getText().toString(),
                dinner, binding.etDinnerTime.getText().toString());

        db.collection("mess_menu").document(todayDate).set(menu)
                .addOnSuccessListener(aVoid -> {
                    // 1. Trigger immediate notification
                    Map<String, Object> updateNotify = new HashMap<>();
                    updateNotify.put("lastUpdate", System.currentTimeMillis());
                    updateNotify.put("message", "Today's Mess Menu updated! Please mark your attendance.");
                    db.collection("updates").document("mess_notification").set(updateNotify);

                    // 2. Post notice for history
                    postMenuUpdateNotice(lunch);

                    showLoading(false);
                    Toast.makeText(this, "Menu updated successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Update Menu Error", e);
                    Toast.makeText(this, "Update Failed: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void postMenuUpdateNotice(String lunchItems) {
        String noticeId = db.collection("notices").document().getId();
        Notice notice = new Notice(noticeId, "Mess Menu Updated", 
                "Today's menu has been updated. Please mark your attendance!", adminName);
        db.collection("notices").document(noticeId).set(notice);
    }

    private void showLoading(boolean show) {
        binding.layoutLoading.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnUpdateMenu.setEnabled(!show);
    }
}
