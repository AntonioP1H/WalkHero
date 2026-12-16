package com.example.walkinghero;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.auth.FirebaseAuth;

public class UserSettingsActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "user_prefs";
    public static final String KEY_IS_KM = "is_km";
    public static final String KEY_IS_CELSIUS = "is_celsius";
    public static final String KEY_IS_LIGHT = "is_light";

    private TextView distanceSetting;
    private TextView distanceMeasurement;
    private TextView degreesSetting;
    private TextView degreesMeasurement;
    private TextView logOut;
    private TextView colorMode;
    private TextView lightDark;
    private boolean isLight = true;
    private boolean isKm = true;
    private boolean isCelsius = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_settings);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        isKm = prefs.getBoolean(KEY_IS_KM, true);
        isCelsius = prefs.getBoolean(KEY_IS_CELSIUS, true);
        isLight = prefs.getBoolean(KEY_IS_LIGHT, true);

        distanceSetting = findViewById(R.id.textKm);
        distanceMeasurement = findViewById(R.id.textKmShow);
        degreesSetting = findViewById(R.id.textDegrees);
        degreesMeasurement = findViewById(R.id.textDegreesShow);
        logOut = findViewById(R.id.textLogOut);
        colorMode = findViewById(R.id.textColorMode);
        lightDark = findViewById(R.id.textLightDark);

        if (distanceMeasurement != null) {
            distanceMeasurement.setText(isKm ? "Km" : "Miles");
        }

        if (degreesMeasurement != null) {
            degreesMeasurement.setText(isCelsius ? "Celsius" : "Fahrenheit");
        }

        if (lightDark != null) {
            lightDark.setText(isLight ? "Light" : "Dark");
        }

        if (distanceSetting != null) {
            distanceSetting.setOnClickListener(v -> onDistancePress());
        }
        if (distanceMeasurement != null) {
            distanceMeasurement.setOnClickListener(v -> onDistancePress());
        }
        if (degreesSetting != null) {
            degreesSetting.setOnClickListener(v -> onDegreesPress());
        }
        if (degreesMeasurement != null) {
            degreesMeasurement.setOnClickListener(v -> onDegreesPress());
        }
        if (colorMode != null) {
            colorMode.setOnClickListener(v -> onColorModePress());
        }
        if (lightDark != null) {
            lightDark.setOnClickListener(v -> onColorModePress());
        }
        if (logOut != null) {
            logOut.setOnClickListener(v -> onLogOutPress());
        }
    }

    public void onDistancePress() {
        isKm = !isKm;
        if (distanceMeasurement != null) {
            distanceMeasurement.setText(isKm ? "Km" : "Miles");
        }
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_IS_KM, isKm)
                .apply();
    }

    public void onDegreesPress() {
        isCelsius = !isCelsius;
        if (degreesMeasurement != null) {
            degreesMeasurement.setText(isCelsius ? "Celsius" : "Fahrenheit");
        }
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_IS_CELSIUS, isCelsius)
                .apply();
    }

    public void onLogOutPress() {
        FirebaseAuth.getInstance().signOut();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(UserSettingsActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    public void onColorModePress() {
        isLight = !isLight;
        if (lightDark != null) {
            lightDark.setText(isLight ? "Light" : "Dark");
        }
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_IS_LIGHT, isLight)
                .apply();
        applyTheme(this);
    }

    public Boolean getIsKm() {
        return isKm;
    }

    public Boolean getIsCelsius() {
        return isCelsius;
    }

    public Boolean getIsLight() {
        return isLight;
    }

    public static boolean isKm(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_KM, true);
    }

    public static boolean isCelsius(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_CELSIUS, true);
    }

    public static boolean isLight(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_LIGHT, true);
    }

    public static void applyTheme(Context context) {
        boolean light = isLight(context);
        if (light) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }
    }
}