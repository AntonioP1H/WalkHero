package com.example.walkinghero;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {
    private Button mButton;
    private EditText mConfirm;
    private TextView mForgot;
    private EditText mPassword;
    private EditText mEmail;

    private boolean mIsLogin = true;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        mButton = findViewById(R.id.buttonSubmit);
        mForgot = findViewById(R.id.textForgot);
        mConfirm = findViewById(R.id.editConfirmPassword);
        mEmail = findViewById(R.id.editEmail);
        mPassword = findViewById(R.id.editPassword);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mForgot != null) {
            mForgot.setOnClickListener(v -> onForgot());
        }
        if (mButton != null) {
            mButton.setOnClickListener(v -> onSubmit());
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (auth != null && auth.getCurrentUser() != null) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        }
    }

    public void onForgot() {
        if (mIsLogin) {
            if (mConfirm != null) {
                mConfirm.setVisibility(View.VISIBLE);
                mConfirm.setEnabled(true);
            }
            if (mButton != null) {
                mButton.setText("Register");
            }
            if (mForgot != null) {
                mForgot.setText("Already have an account? Login");
            }
            mIsLogin = false;
        } else {
            if (mConfirm != null) {
                mConfirm.setVisibility(View.GONE);
            }
            if (mButton != null) {
                mButton.setText("Login");
            }
            if (mForgot != null) {
                mForgot.setText("Don't have an account? Register");
            }
            mIsLogin = true;
        }
    }

    public void onSubmit() {
        String email = mEmail != null ? mEmail.getText().toString().trim() : "";
        String password = mPassword != null ? mPassword.getText().toString().trim() : "";
        String confirmPassword = mConfirm != null ? mConfirm.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        if (mIsLogin) {
            // Firebase Login
            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(LoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            String errorMsg = task.getException() != null ? task.getException().getMessage() : "Login failed";
                            Toast.makeText(LoginActivity.this, "Login failed: " + errorMsg, Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            // Firebase Registration
            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser user = auth.getCurrentUser();
                            if (user != null) {
                                String userId = user.getUid();
                                Map<String, Object> userData = new HashMap<>();
                                userData.put("email", email);
                                userData.put("isAdmin", true);
                                userData.put("timestamp", FieldValue.serverTimestamp());

                                db.collection("users").document(userId)
                                        .set(userData)
                                        .addOnSuccessListener(aVoid -> {
                                            Toast.makeText(LoginActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                            startActivity(intent);
                                            finish();
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(LoginActivity.this, "Failed to save user profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                        });
                            }
                        } else {
                            String errorMsg = task.getException() != null ? task.getException().getMessage() : "Registration failed";
                            Toast.makeText(LoginActivity.this, "Registration failed: " + errorMsg, Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }
}