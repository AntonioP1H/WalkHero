package com.example.walkinghero;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class UserSettingsActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "user_prefs";
    public static final String KEY_IS_KM = "is_km";
    public static final String KEY_IS_CELSIUS = "is_celsius";

    private TextView distanceSetting;
    private TextView distanceMeasurement;
    private TextView degreesSetting;
    private TextView degreesMeasurement;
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

        distanceSetting = findViewById(R.id.textKm);
        distanceMeasurement = findViewById(R.id.textKmShow);
        degreesSetting = findViewById(R.id.textDegrees);
        degreesMeasurement = findViewById(R.id.textDegreesShow);

        if (distanceMeasurement != null) {
            distanceMeasurement.setText(isKm ? "Km" : "Miles");
        }

        if (degreesMeasurement != null) {
            degreesMeasurement.setText(isCelsius ? "Celsius" : "Fahrenheit");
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

    public Boolean getIsKm() {
        return isKm;
    }

    public Boolean getIsCelsius() {
        return isCelsius;
    }

    public static boolean isKm(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_KM, true);
    }

    public static boolean isCelsius(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_CELSIUS, true);
    }
}