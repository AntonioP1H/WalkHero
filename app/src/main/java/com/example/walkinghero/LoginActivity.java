package com.example.walkinghero;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    private Button mButton;
    private EditText mConfirm;
    private TextView mForgot;
    private boolean mIsLogin = true;
    private String user = "admin";
    private String password = "admin";
    private EditText mPassword;
    private EditText mEmail;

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
        mForgot.setOnClickListener(v -> onForgot());
        mButton.setOnClickListener(v -> onSubmit());
    }

    public void onForgot() {
        if (mIsLogin) {
            mConfirm.setVisibility(View.VISIBLE);
            mConfirm.setEnabled(true);
            mButton.setText("Register");
            mForgot.setText("Login");
            Toast.makeText(this, "Forgot password clicked", Toast.LENGTH_SHORT).show();
            mIsLogin = false;
        } else {
            mConfirm.setVisibility(View.INVISIBLE);
            mButton.setText("Login");
            mForgot.setText("Forgot Password?");
            Toast.makeText(this, "Login clicked", Toast.LENGTH_SHORT).show();
            mIsLogin = true;
        }
    }

    public void onSubmit() {
        if (user.equals(mEmail.getText().toString()) &&
                password.equals(mPassword.getText().toString())) {
            Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show();
        }
    }
}