package com.priyanka.hostelmanagement.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.priyanka.hostelmanagement.R;
import com.priyanka.hostelmanagement.databinding.ActivityRegisterBinding;
import com.priyanka.hostelmanagement.models.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private int currentStep = 1;
    private static final int TOTAL_STEPS = 3;
    private boolean isStudent = true;

    // Form data
    private String fullName = "";
    private String uidOrRoll = "";
    private String email = "";
    private String mobile = "";
    private String branch = "";
    private String hostelBlock = "";
    private String roomNumber = "";
    private String year = "";
    private String password = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        setupRoleSelector();
        setupDropdowns();
        setupPasswordStrengthIndicator();
        setupClickListeners();
        updateStepUI();
    }

    private void setupRoleSelector() {
        binding.roleTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isStudent = tab.getPosition() == 0;
                currentStep = 1; // Reset to step 1 on role change
                updateRoleUI();
                updateStepUI();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void updateRoleUI() {
        if (isStudent) {
            binding.layoutProgressSteps.setVisibility(View.VISIBLE);
            binding.tilRollNumber.setHint("Roll Number");
        } else {
            binding.layoutProgressSteps.setVisibility(View.GONE);
            binding.tilRollNumber.setHint("Admin UID");
        }
    }

    private void setupDropdowns() {
        String[] hostelBlocks = getResources().getStringArray(R.array.hostel_blocks);
        ArrayAdapter<String> blockAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, hostelBlocks);
        binding.actvHostelBlock.setAdapter(blockAdapter);

        List<String> roomNumbers = new ArrayList<>();
        for (int i = 101; i <= 150; i++) roomNumbers.add("Room " + i);
        ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roomNumbers);
        binding.actvRoomNumber.setAdapter(roomAdapter);

        String[] years = getResources().getStringArray(R.array.academic_years);
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, years);
        binding.actvYear.setAdapter(yearAdapter);
    }

    private void setupPasswordStrengthIndicator() {
        binding.etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                updatePasswordStrength(s.toString());
            }
        });
    }

    private void updatePasswordStrength(String password) {
        if (password.isEmpty()) {
            binding.layoutPasswordStrength.setVisibility(View.GONE);
            return;
        }
        binding.layoutPasswordStrength.setVisibility(View.VISIBLE);
        int score = 0;
        if (password.length() >= 8) score++;
        if (Pattern.compile("[a-z]").matcher(password).find() && Pattern.compile("[A-Z]").matcher(password).find()) score++;
        if (Pattern.compile("\\d").matcher(password).find()) score++;
        if (Pattern.compile("[!@#$%^&*(),.?\":{}|<>]").matcher(password).find()) score++;

        binding.strengthBar1.setBackgroundResource(R.drawable.bg_strength_bar_inactive);
        binding.strengthBar2.setBackgroundResource(R.drawable.bg_strength_bar_inactive);
        binding.strengthBar3.setBackgroundResource(R.drawable.bg_strength_bar_inactive);
        binding.strengthBar4.setBackgroundResource(R.drawable.bg_strength_bar_inactive);

        if (score >= 1) binding.strengthBar1.setBackgroundResource(R.drawable.bg_strength_weak);
        if (score >= 2) binding.strengthBar2.setBackgroundResource(R.drawable.bg_strength_fair);
        if (score >= 3) binding.strengthBar3.setBackgroundResource(R.drawable.bg_strength_good);
        if (score >= 4) binding.strengthBar4.setBackgroundResource(R.drawable.bg_strength_strong);
    }

    private void setupClickListeners() {
        binding.btnNext.setOnClickListener(v -> {
            if (validateCurrentStep()) {
                if (isStudent && currentStep < TOTAL_STEPS) {
                    currentStep++;
                    updateStepUI();
                } else if (!isStudent && currentStep == 1) {
                    currentStep = 3; // Admins skip Step 2
                    updateStepUI();
                } else {
                    submitRegistration();
                }
            }
        });

        binding.btnBack.setOnClickListener(v -> {
            if (isStudent && currentStep > 1) {
                currentStep--;
            } else if (!isStudent && currentStep == 3) {
                currentStep = 1;
            }
            updateStepUI();
        });

        binding.tvLogin.setOnClickListener(v -> finish());
    }

    private void updateStepUI() {
        updateStepIndicator(binding.stepIndicator1, 1);
        updateStepIndicator(binding.stepIndicator2, 2);
        updateStepIndicator(binding.stepIndicator3, 3);

        binding.layoutStep1.setVisibility(currentStep == 1 ? View.VISIBLE : View.GONE);
        binding.layoutStep2.setVisibility(currentStep == 2 ? View.VISIBLE : View.GONE);
        binding.layoutStep3.setVisibility(currentStep == 3 ? View.VISIBLE : View.GONE);

        binding.btnBack.setVisibility(currentStep > 1 ? View.VISIBLE : View.GONE);
        binding.btnNext.setText(currentStep == TOTAL_STEPS ? "Create Account" : "Continue");
    }

    private void updateStepIndicator(View indicator, int step) {
        if (indicator instanceof android.widget.TextView) {
            android.widget.TextView tv = (android.widget.TextView) indicator;
            if (currentStep > step) {
                tv.setBackgroundResource(R.drawable.bg_step_completed);
                tv.setText("");
            } else if (currentStep == step) {
                tv.setBackgroundResource(R.drawable.bg_step_active);
                tv.setText(String.valueOf(step));
            } else {
                tv.setBackgroundResource(R.drawable.bg_step_inactive);
                tv.setText(String.valueOf(step));
            }
        }
    }

    private boolean validateCurrentStep() {
        if (currentStep == 1) return validateStep1();
        if (currentStep == 2) return validateStep2();
        if (currentStep == 3) return validateStep3();
        return false;
    }

    private boolean validateStep1() {
        fullName = binding.etFullName.getText().toString().trim();
        uidOrRoll = binding.etRollNumber.getText().toString().trim();
        email = binding.etEmail.getText().toString().trim();
        mobile = binding.etMobile.getText().toString().trim();

        if (fullName.isEmpty()) { binding.tilFullName.setError("Name required"); return false; }
        if (uidOrRoll.isEmpty()) { binding.tilRollNumber.setError("UID/Roll required"); return false; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { binding.tilEmail.setError("Valid email required"); return false; }
        if (mobile.length() != 10) { binding.tilMobile.setError("10-digit mobile required"); return false; }
        
        binding.tilFullName.setError(null);
        binding.tilRollNumber.setError(null);
        binding.tilEmail.setError(null);
        binding.tilMobile.setError(null);
        return true;
    }

    private boolean validateStep2() {
        branch = binding.etBranch.getText().toString().trim();
        hostelBlock = binding.actvHostelBlock.getText().toString().trim();
        roomNumber = binding.actvRoomNumber.getText().toString().trim();
        year = binding.actvYear.getText().toString().trim();

        if (branch.isEmpty()) { binding.tilBranch.setError("Branch required"); return false; }
        if (hostelBlock.isEmpty()) { binding.tilHostelBlock.setError("Block required"); return false; }
        if (roomNumber.isEmpty()) { binding.tilRoomNumber.setError("Room required"); return false; }
        if (year.isEmpty()) { binding.tilYear.setError("Year required"); return false; }

        binding.tilBranch.setError(null);
        binding.tilHostelBlock.setError(null);
        binding.tilRoomNumber.setError(null);
        binding.tilYear.setError(null);
        return true;
    }

    private boolean validateStep3() {
        password = binding.etPassword.getText().toString();
        if (password.length() < 6) { binding.tilPassword.setError("Min 6 characters"); return false; }
        if (!binding.cbTerms.isChecked()) { Toast.makeText(this, "Accept terms", Toast.LENGTH_SHORT).show(); return false; }
        return true;
    }

    private void submitRegistration() {
        showLoading(true);
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        saveUserToFirestore(task.getResult().getUser().getUid());
                    } else {
                        showLoading(false);
                        Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveUserToFirestore(String uid) {
        Map<String, Object> user = new HashMap<>();
        user.put("userId", uid);
        user.put("name", fullName);
        user.put("rollNumber", uidOrRoll);
        user.put("email", email);
        user.put("phoneNumber", mobile);
        user.put("role", isStudent ? "student" : "admin");

        if (isStudent) {
            user.put("department", branch);
            user.put("block", hostelBlock);
            user.put("roomNumber", roomNumber);
            user.put("year", year);
        }

        db.collection("users").document(uid).set(user)
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    new AlertDialog.Builder(this)
                            .setTitle("Success")
                            .setMessage("Account created successfully!")
                            .setPositiveButton("Login", (d, w) -> finish())
                            .show();
                });
    }

    private void showLoading(boolean show) {
        binding.layoutLoading.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnNext.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}
