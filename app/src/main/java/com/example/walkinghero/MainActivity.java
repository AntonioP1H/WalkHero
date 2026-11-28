package com.example.walkinghero;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.Group;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity
        implements OnMapReadyCallback {
    private static final String TAG = "MainActivity";
    private FrameLayout mainContentContainer;
    private View menuOverlay;
    private FloatingActionButton btnMainMenu;
    private Group mainMenuGroup;
    private LocationHelper locationHelper;
    private GoogleMap googleMap;
    private LatLng pendingLocation;
    private boolean locationRequestStarted = false;
    private boolean liveTrackingStarted = false;
    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean fineGranted = Boolean.TRUE.equals(
                                result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false));
                        boolean coarseGranted = Boolean.TRUE.equals(
                                result.getOrDefault(
                                        Manifest.permission.ACCESS_COARSE_LOCATION,false));
                        if (fineGranted || coarseGranted) {
                            enableMyLocation();
                            requestLocation();
                        } else {
                            Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mainContentContainer = findViewById(R.id.mainContentContainer);
        menuOverlay = findViewById(R.id.menuOverlay);
        btnMainMenu = findViewById(R.id.btnMainMenu);
        mainMenuGroup = findViewById(R.id.mainMenuGroup);
        if (btnMainMenu != null) {
            btnMainMenu.setOnClickListener(v -> openMenu());
        }
        View closeButton = findViewById(R.id.btnCloseMenu);
        if (closeButton != null) {
            closeButton.setOnClickListener(v -> closeMenu());
        }
        if (menuOverlay != null) {
            menuOverlay.setOnClickListener(v -> closeMenu());
        }
        setMenuItemClick(R.id.btnWeather, WeatherActivity.class);
        /*
        setMenuItemClick(R.id.btnAchievements, AchievementActivity.class);
        setMenuItemClick(R.id.btnHistory, HistoryActivity.class);
        setMenuItemClick(R.id.btnStartRoute, RouteActivity.class);
        setMenuItemClick(R.id.btnSettings, SettingsActivity.class);
        setMenuItemClick(R.id.btnAccount, AccountActivity.class);
        */
        locationHelper = new LocationHelper(this);
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            Log.e(TAG, "Map fragment not found. Check activity_main.xml");
        }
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
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(true);
        enableMyLocation();
        if (pendingLocation != null) {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(pendingLocation, 16f));
        } else {
            requestLocation();
        }
    }
    private void enableMyLocation() {
        if (googleMap == null || locationHelper == null) {
            return;
        }
        if (locationHelper.hasLocationPermission()) {
            try {
                googleMap.setMyLocationEnabled(true);
            } catch (SecurityException e) {
                Log.e(TAG, "Unable to enable location layer", e);
            }
        }
    }
    private void requestLocation() {
        if (locationHelper == null || !locationHelper.hasLocationPermission()
                || locationRequestStarted) {
            return;
        }
        locationRequestStarted = true;
        locationHelper.getCurrentLocation(
                new LocationHelper.LocationCallback() {
                    @Override
                    public void onLocationResult(double latitude, double longitude) {
                        LatLng currentLocation = new LatLng(latitude, longitude);
                        runOnUiThread(() -> {
                            pendingLocation = currentLocation;
                            if (googleMap != null) {
                                googleMap.animateCamera(
                                        CameraUpdateFactory.newLatLngZoom(
                                                currentLocation,
                                                16f
                                        )
                                );
                            }
                        });
                    }

                    @Override
                    public void onLocationError(String message) {
                        locationRequestStarted = false;
                        runOnUiThread(() ->
                                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show()
                        );
                    }
                }
        );
    }

    private void startLiveTracking() {

        if (liveTrackingStarted || !locationHelper.hasLocationPermission()) {
            return;
        }
        liveTrackingStarted = true;
        locationHelper.startLocationUpdates(
                new LocationHelper.LocationCallback() {
                    @Override
                    public void onLocationResult(double latitude, double longitude) {
                        LatLng position = new LatLng(latitude, longitude);
                        if (googleMap != null) {
                            googleMap.animateCamera(
                                    CameraUpdateFactory.newLatLngZoom(position,17f)
                            );
                        }
                    }
                    @Override
                    public void onLocationError(String message) {
                        Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void openMenu() {
        if (btnMainMenu != null) {
            btnMainMenu.setVisibility(View.GONE);
        }
        if (mainMenuGroup != null) {
            mainMenuGroup.setVisibility(View.VISIBLE);
        }
        if (menuOverlay != null) {
            menuOverlay.setVisibility(View.VISIBLE);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && mainContentContainer != null) {
            mainContentContainer.setRenderEffect(
                    RenderEffect.createBlurEffect(22f, 22f,
                            Shader.TileMode.CLAMP
                    )
            );
        }
    }
    private void closeMenu() {
        if (mainMenuGroup != null) {
            mainMenuGroup.setVisibility(View.GONE);
        }
        if (menuOverlay != null) {
            menuOverlay.setVisibility(View.GONE);
        }
        if (btnMainMenu != null) {
            btnMainMenu.setVisibility(View.VISIBLE);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && mainContentContainer != null) {
            mainContentContainer.setRenderEffect(null);
        }
    }
    private void setMenuItemClick(int id, Class<? extends Activity> destination) {
        FloatingActionButton button = findViewById(id);
        if (button == null) {
            Log.e(TAG, "Menu button missing from XML: " + id);
            return;
        }
        button.setOnClickListener(v -> {
            closeMenu();
            Intent intent = new Intent(
                    MainActivity.this,
                    destination
            );
            startActivity(intent);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationHelper != null) {locationHelper.cancel();}
    }
}
