package com.priyanka.hostelmanagement.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.priyanka.hostelmanagement.R;
import com.priyanka.hostelmanagement.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private ActivityLoginBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private boolean isAdminPortal = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        setupPortalTabs();
        setupClickListeners();
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            checkUserDataAndNavigate(currentUser.getUid());
        }
    }

    private void setupPortalTabs() {
        binding.roleTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isAdminPortal = tab.getPosition() == 1;
                updateUIForPortal();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void updateUIForPortal() {
        if (isAdminPortal) {
            binding.tvLoginTitle.setText("Admin Sign In");
            binding.llCreateAccount.setVisibility(View.GONE);
        } else {
            binding.tvLoginTitle.setText("Student Sign In");
            binding.llCreateAccount.setVisibility(View.VISIBLE);
        }
    }

    private void setupClickListeners() {
        binding.btnSignIn.setOnClickListener(v -> {
            if (validateInputs()) {
                performLogin();
            }
        });

        binding.tvCreateAccount.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        binding.tvForgotPassword.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim();
            if (email.isEmpty()) {
                binding.tilEmail.setError("Enter email to reset password");
                return;
            }
            sendPasswordResetEmail(email);
        });
    }

    private boolean validateInputs() {
        boolean isValid = true;
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString();

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Valid email required");
            isValid = false;
        } else {
            binding.tilEmail.setError(null);
        }

        if (password.isEmpty()) {
            binding.tilPassword.setError("Password required");
            isValid = false;
        } else {
            binding.tilPassword.setError(null);
        }

        return isValid;
    }

    private void performLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString();

        showLoading(true);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            checkUserDataAndNavigate(user.getUid());
                        }
                    } else {
                        showLoading(false);
                        String error = task.getException() != null ? task.getException().getMessage() : "Authentication failed";
                        Toast.makeText(LoginActivity.this, error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkUserDataAndNavigate(String uid) {
        db.collection("users").document(uid).get()
                .addOnCompleteListener(task -> {
                    showLoading(false);
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document != null && document.exists()) {
                            String role = document.getString("role");
                            Log.d(TAG, "User role: " + role);
                            
                            if (role != null && role.equalsIgnoreCase("admin")) {
                                navigateToAdminDashboard();
                            } else {
                                navigateToDashboard();
                            }
                        } else {
                            Log.e(TAG, "Document does not exist for UID: " + uid);
                            Toast.makeText(this, "User profile not found. Please register again.", Toast.LENGTH_LONG).show();
                            mAuth.signOut();
                        }
                    } else {
                        Log.e(TAG, "Error fetching document", task.getException());
                        Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showLoading(boolean show) {
        binding.btnSignIn.setVisibility(show ? View.GONE : View.VISIBLE);
        binding.layoutLoading.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void navigateToDashboard() {
        startActivity(new Intent(this, StudentDashboardActivity.class));
        finish();
    }

    private void navigateToAdminDashboard() {
        startActivity(new Intent(this, AdminDashboardActivity.class));
        finish();
    }

    private void sendPasswordResetEmail(String email) {
        mAuth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Reset link sent!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
