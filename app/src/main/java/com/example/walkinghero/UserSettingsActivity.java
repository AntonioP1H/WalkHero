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

    private TextView distanceSetting;
    private TextView distanceMeasurement;
    private boolean isKm = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_settings);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        isKm = prefs.getBoolean(KEY_IS_KM, true);

        distanceSetting = findViewById(R.id.textKm);
        distanceMeasurement = findViewById(R.id.textKmShow);

        if (distanceMeasurement != null) {
            distanceMeasurement.setText(isKm ? "Km" : "Miles");
        }

        if (distanceSetting != null) {
            distanceSetting.setOnClickListener(v -> onDistancePress());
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

    public Boolean getIsKm() {
        return isKm;
    }

    public static boolean isKm(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_KM, true);
    }
}