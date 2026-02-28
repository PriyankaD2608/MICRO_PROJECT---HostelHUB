package com.priyanka.hostelmanagement.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.priyanka.hostelmanagement.adapters.PassHistoryAdapter;
import com.priyanka.hostelmanagement.databinding.ActivityPassRequestBinding;
import com.priyanka.hostelmanagement.models.Pass;
import com.priyanka.hostelmanagement.models.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class PassRequestActivity extends AppCompatActivity {

    private ActivityPassRequestBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private User currentUser;
    private Calendar calendar = Calendar.getInstance();
    private List<Pass> historyList = new ArrayList<>();
    private PassHistoryAdapter historyAdapter;
    private static final String TAG = "PassRequestActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPassRequestBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        setupToolbar();
        setupTabs();
        setupPickers();
        setupRecyclerView();
        loadUserData();
        loadActivePass();
        loadPassHistory();

        binding.btnSubmitRequest.setOnClickListener(v -> submitPassRequest());
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    binding.cardRequestForm.setVisibility(View.VISIBLE);
                    binding.tvFormTitle.setVisibility(View.VISIBLE);
                    binding.rvPassHistory.setVisibility(View.GONE);
                    loadActivePass();
                } else {
                    binding.cardRequestForm.setVisibility(View.GONE);
                    binding.tvFormTitle.setVisibility(View.GONE);
                    binding.cardActivePass.setVisibility(View.GONE);
                    binding.rvPassHistory.setVisibility(View.VISIBLE);
                    loadPassHistory();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        String[] passTypes = {"Home Visit", "Local Outing", "Emergency", "Other"};
        ArrayAdapter<String> dropdownAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, passTypes);
        binding.spinnerPassType.setAdapter(dropdownAdapter);
    }

    private void setupPickers() {
        binding.etOutDate.setOnClickListener(v -> showDatePicker(binding.etOutDate));
        binding.etReturnDate.setOnClickListener(v -> showDatePicker(binding.etReturnDate));
        binding.etOutTime.setOnClickListener(v -> showTimePicker(binding.etOutTime));
        binding.etReturnTime.setOnClickListener(v -> showTimePicker(binding.etReturnTime));
    }

    private void showDatePicker(android.widget.EditText editText) {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            editText.setText(sdf.format(calendar.getTime()));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker(android.widget.EditText editText) {
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            calendar.set(Calendar.MINUTE, minute);
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            editText.setText(sdf.format(calendar.getTime()));
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show();
    }

    private void setupRecyclerView() {
        historyAdapter = new PassHistoryAdapter(historyList);
        binding.rvPassHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPassHistory.setAdapter(historyAdapter);
    }

    private void loadUserData() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        db.collection("users").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                currentUser = documentSnapshot.toObject(User.class);
                if (currentUser != null) {
                    binding.etStudentName.setText(currentUser.getName());
                    binding.etStudentUid.setText(currentUser.getRollNumber());
                    binding.etDepartment.setText(currentUser.getDepartment());
                }
            }
        });
    }

    private void loadActivePass() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        db.collection("passes")
                .whereEqualTo("userId", uid)
                .whereEqualTo("status", "APPROVED")
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot doc = queryDocumentSnapshots.getDocuments().get(0);
                        Pass activePass = doc.toObject(Pass.class);
                        if (activePass != null) {
                            showActivePass(activePass);
                        }
                    } else {
                        binding.cardActivePass.setVisibility(View.GONE);
                    }
                });
    }

    private void showActivePass(Pass pass) {
        binding.cardActivePass.setVisibility(View.VISIBLE);
        binding.tvActiveName.setText(pass.getStudentName());
        binding.tvActiveId.setText("ID: " + pass.getPassId());
        binding.tvActiveOutTime.setText(pass.getOutTime());
        binding.tvActiveReturnTime.setText(pass.getReturnTime());

        try {
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix matrix = writer.encode(pass.getPassId(), BarcodeFormat.QR_CODE, 400, 400);
            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap bitmap = encoder.createBitmap(matrix);
            binding.ivQrCode.setImageBitmap(bitmap);
        } catch (WriterException e) {
            e.printStackTrace();
        }
    }

    private void submitPassRequest() {
        if (currentUser == null) {
            Toast.makeText(this, "User profile not loaded. Please wait.", Toast.LENGTH_SHORT).show();
            return;
        }

        String passType = binding.spinnerPassType.getText().toString();
        String outDate = binding.etOutDate.getText().toString();
        String outTime = binding.etOutTime.getText().toString();
        String returnDate = binding.etReturnDate.getText().toString();
        String returnTime = binding.etReturnTime.getText().toString();
        String destination = binding.etDestination.getText().toString();
        String emergencyContact = binding.etEmergencyContact.getText().toString();

        if (passType.isEmpty() || outDate.isEmpty() || outTime.isEmpty() || destination.isEmpty() || emergencyContact.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String passId = "PASS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        // Ensure fields are not null by using empty string defaults
        String name = currentUser.getName() != null ? currentUser.getName() : "Unknown";
        String roll = currentUser.getRollNumber() != null ? currentUser.getRollNumber() : "";
        String dept = currentUser.getDepartment() != null ? currentUser.getDepartment() : "";
        String phone = currentUser.getPhoneNumber() != null ? currentUser.getPhoneNumber() : "";

        Pass newPass = new Pass(passId, mAuth.getUid(), name, roll, dept, phone, passType, 
                outDate, outTime, returnDate, returnTime, destination, emergencyContact, "PENDING");

        Log.d(TAG, "Submitting pass: " + passId);

        db.collection("passes").document(passId).set(newPass)
                .addOnSuccessListener(aVoid -> {
                    triggerAdminPassNotification(name);
                    Toast.makeText(this, "Request submitted successfully", Toast.LENGTH_SHORT).show();
                    clearForm();
                    loadPassHistory();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error submitting pass", e);
                    Toast.makeText(this, "Failed: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void triggerAdminPassNotification(String studentName) {
        Map<String, Object> updateNotify = new HashMap<>();
        updateNotify.put("lastUpdate", System.currentTimeMillis());
        updateNotify.put("message", "New Gate Pass request from: " + studentName);
        db.collection("updates").document("pass_notification").set(updateNotify);
    }

    private void clearForm() {
        binding.spinnerPassType.setText("");
        binding.etOutDate.setText("");
        binding.etOutTime.setText("");
        binding.etReturnDate.setText("");
        binding.etReturnTime.setText("");
        binding.etDestination.setText("");
        binding.etEmergencyContact.setText("");
    }

    private void loadPassHistory() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        db.collection("passes")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    historyList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Pass pass = doc.toObject(Pass.class);
                        if (pass != null && !"APPROVED".equals(pass.getStatus())) {
                            historyList.add(pass);
                        }
                    }
                    historyAdapter.notifyDataSetChanged();
                });
    }
}
