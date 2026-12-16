package com.example.walkinghero;

import androidx.appcompat.app.AppCompatActivity;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import android.Manifest;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

public class WeatherActivity extends AppCompatActivity {

    private static final String TAG = "WeatherApp";
    // Replace with your actual OpenWeather API Key
    private static final String API_KEY = ApiKeys.WEATHER_API_KEY;

    private TextView tvCity, tvTemperature, tvDescription, tvHumidity;
    private ProgressBar progressBar;
    private LocationHelper locationHelper;
    private ImageView weatherIconImageView;
    private Double currentTempCelsius = null;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);

                if (Boolean.TRUE.equals(fineGranted) || Boolean.TRUE.equals(coarseGranted)) {
                    requestLocation();
                } else {
                    Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        tvCity = findViewById(R.id.tvCity);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvDescription = findViewById(R.id.tvDescription);
        tvHumidity = findViewById(R.id.tvHumidity);
        progressBar = findViewById(R.id.progressBar);
        weatherIconImageView = findViewById(R.id.weatherIconImageView);

        locationHelper = new LocationHelper(this);
        if (locationHelper.hasLocationPermission()) {
            requestLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentTempCelsius != null) {
            displayTemperature(currentTempCelsius);
        }
    }

    private void displayTemperature(double tempCelsius) {
        if (tvTemperature == null) return;
        boolean isCelsius = UserSettingsActivity.isCelsius(this);
        if (isCelsius) {
            tvTemperature.setText(String.format(Locale.getDefault(), "Temperature: %.1f°C", tempCelsius));
        } else {
            double tempFahrenheit = (tempCelsius * 9.0 / 5.0) + 32.0;
            tvTemperature.setText(String.format(Locale.getDefault(), "Temperature: %.1f°F", tempFahrenheit));
        }
    }

    private void fetchWeatherData(double LATITUDE, double LONGITUDE) {
        progressBar.setVisibility(View.VISIBLE); // Show progress bar

        String url = "https://api.openweathermap.org/data/2.5/weather?" +
                "lat=" + LATITUDE + "&lon=" + LONGITUDE +
                "&units=metric&appid=" + API_KEY;

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressBar.setVisibility(View.GONE); // Hide progress bar
                        try {
                            // Parse JSON response
                            String cityName = response.getString("name");

                            JSONObject main = response.getJSONObject("main");
                            currentTempCelsius = main.getDouble("temp");
                            int humidity = main.getInt("humidity");

                            JSONArray weatherArray = response.getJSONArray("weather");
                            JSONObject weatherObject = weatherArray.getJSONObject(0);
                            String description = weatherObject.getString("description");

                            // Update UI
                            tvCity.setText("City: " + cityName);
                            displayTemperature(currentTempCelsius);
                            tvDescription.setText("Description: " + description);
                            tvHumidity.setText("Humidity: " + humidity + "%");
                            weatherIconImageView.setImageResource(WeatherIconMapper.getIconResId(weatherObject.getInt("id")));

                        } catch (JSONException e) {
                            Log.e(TAG, "JSON parsing error: " + e.getMessage());
                            Toast.makeText(WeatherActivity.this, "Error parsing weather data.", Toast.LENGTH_SHORT).show();
                            tvCity.setText("City: Error");
                            tvTemperature.setText("Temperature: N/A");
                            tvDescription.setText("Description: N/A");
                            tvHumidity.setText("Humidity: N/A");
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        progressBar.setVisibility(View.GONE); // Hide progress bar
                        Log.e(TAG, "Volley error: " + error.getMessage());
                        Toast.makeText(WeatherActivity.this, "Error fetching weather data. Check internet or API key.", Toast.LENGTH_LONG).show();
                        tvCity.setText("City: Error");
                        tvTemperature.setText("Temperature: N/A");
                        tvDescription.setText("Description: N/A");
                        tvHumidity.setText("Humidity: N/A");
                    }
                });

        // Add the request to the RequestQueue
        AppController.getInstance().addToRequestQueue(jsonObjectRequest);
    }

    private void requestLocation() {
        locationHelper.getCurrentLocation(new LocationHelper.LocationCallback() {
            @Override
            public void onLocationResult(double latitude, double longitude) {
                fetchWeatherData(latitude, longitude);
            }
            @Override
            public void onLocationError(String message) {
                Toast.makeText(WeatherActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        locationHelper.cancel();
    }
}
