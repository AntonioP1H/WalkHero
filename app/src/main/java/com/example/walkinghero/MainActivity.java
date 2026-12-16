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
import android.widget.LinearLayout;
import android.widget.TextView;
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

import java.util.Locale;

import android.view.Menu;
import android.view.MenuItem;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity
        implements OnMapReadyCallback {
    private static final String TAG = "MainActivity";
    private FrameLayout mainContentContainer;
    private View menuOverlay;
    private FloatingActionButton btnMainMenu;
    private FloatingActionButton btnStartRoute;
    private Group mainMenuGroup;
    private LocationHelper locationHelper;
    private GoogleMap googleMap;
    private LatLng pendingLocation;
    private boolean locationRequestStarted = false;
    private boolean liveTrackingStarted = false;

    private FirebaseFirestore db;
    private boolean isAdmin = false;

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

    private TrackRecorder trackRecorder;
    private TrackMapRenderer trackRenderer;
    private DebugLocationController debugController;
    private LatLng simulatedPosition;
    private static final LatLng DEBUG_START =
            new LatLng(44.856480, 24.869182);
    private boolean debugMode = false;

    private TextView txtDebugPosition;
    private TextView txtDistance;

    private boolean isTracking = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mainContentContainer = findViewById(R.id.mainContentContainer);
        menuOverlay = findViewById(R.id.menuOverlay);
        btnMainMenu = findViewById(R.id.btnMainMenu);
        mainMenuGroup = findViewById(R.id.mainMenuGroup);
        btnStartRoute = findViewById(R.id.btnStartRoute);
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
        setMenuItemClick(R.id.btnAchievements, AchievementActivity.class);
        btnStartRoute.setOnClickListener(v -> onToggleTracking());
        setMenuItemClick(R.id.btnSettings, UserSettingsActivity.class);
        /*
        setMenuItemClick(R.id.btnHistory, HistoryActivity.class);
        setMenuItemClick(R.id.btnStartRoute, RouteActivity.class);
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

        trackRecorder = new TrackRecorder();

        db = FirebaseFirestore.getInstance();
        loadAdminStatus();
        if(isAdmin) debugMode = true;

        debugController = new DebugLocationController();

        simulatedPosition = DEBUG_START;

        txtDebugPosition = findViewById(R.id.txtDebugPosition);
        txtDistance = findViewById(R.id.txtDistance);

        View debugControls = findViewById(R.id.debugControls);

        if (debugControls != null) {
            debugControls.setVisibility(
                    debugMode ? View.VISIBLE : View.GONE
            );
        }
        bindDebugButton(
                R.id.btnUp,
                DebugLocationController.Direction.NORTH
        );
        bindDebugButton(
                R.id.btnDown,
                DebugLocationController.Direction.SOUTH
        );
        bindDebugButton(
                R.id.btnLeft,
                DebugLocationController.Direction.WEST
        );
        bindDebugButton(
                R.id.btnRight,
                DebugLocationController.Direction.EAST
        );
    }

    private void onToggleTracking() {
        toggleTracking();
        closeMenu();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        trackRenderer = new TrackMapRenderer(googleMap);
        googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(true);
        enableMyLocation();
        if (debugMode) {
            simulatedPosition = DEBUG_START;
            googleMap.moveCamera(
                    CameraUpdateFactory.newLatLngZoom(
                            DEBUG_START,
                            18f
                    )
            );
        } else if (pendingLocation != null) {
            googleMap.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                            pendingLocation,
                            16f
                    )
            );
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
                            if (googleMap != null && !debugMode) {
                                googleMap.animateCamera(
                                        CameraUpdateFactory.newLatLngZoom(
                                                currentLocation,
                                                17f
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

    private void loadAdminStatus() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        isAdmin = false;
        invalidateOptionsMenu();
        if (user == null) {
            finish();
            return;
        }
        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        Boolean admin = document.getBoolean("isAdmin");
                        isAdmin = Boolean.TRUE.equals(admin);
                    } else {
                        isAdmin = false;
                    }
                    invalidateOptionsMenu();
                })
                .addOnFailureListener(e -> {
                    isAdmin = false;
                    invalidateOptionsMenu();
                    Toast.makeText(
                            this,
                            "Could not verify permissions",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }

    private void toggleTracking() {
        if (!trackRecorder.isRecording()) {
            if (googleMap == null || trackRenderer == null) {
                Toast.makeText(
                        this,
                        "Map is not ready yet",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
            trackRenderer.clearTrack();
            trackRecorder.start();
            isTracking = true;
            if (debugMode) {
                simulatedPosition = DEBUG_START;
                trackRecorder.addPoint(simulatedPosition);
                googleMap.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(
                                simulatedPosition,
                                18f
                        )
                );
                updateTrackDisplay();
                Toast.makeText(
                        this,
                        "Debug tracking started",
                        Toast.LENGTH_SHORT
                ).show();
            } else {
                if (locationHelper == null ||
                        !locationHelper.hasLocationPermission()) {
                    trackRecorder.stop();
                    isTracking = false;
                    Toast.makeText(
                            this,
                            "Location permission required",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }
                locationHelper.startLocationUpdates(
                        new LocationHelper.LocationCallback() {
                            @Override
                            public void onLocationResult(
                                    double latitude,
                                    double longitude) {
                                LatLng position = new LatLng(
                                        latitude,
                                        longitude
                                );
                                runOnUiThread(() -> {
                                    if (!trackRecorder.isRecording()) {
                                        return;
                                    }
                                    if (trackRecorder.addPoint(position)) {
                                        updateTrackDisplay();
                                        googleMap.animateCamera(
                                                CameraUpdateFactory.newLatLng(position)
                                        );
                                    }
                                });
                            }
                            @Override
                            public void onLocationError(String message) {
                                runOnUiThread(() ->
                                        Toast.makeText(
                                                MainActivity.this,
                                                message,
                                                Toast.LENGTH_SHORT
                                        ).show()
                                );
                            }
                        }
                );
            }
        } else {
            trackRecorder.stop();
            isTracking = false;
            if (!debugMode && locationHelper != null) {
                locationHelper.stopLocationUpdates();
            }
            Toast.makeText(
                    this,
                    "Tracking stopped",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
    private void moveDebugLocation(
            DebugLocationController.Direction direction) {
        if (!debugMode ||
                trackRecorder == null ||
                !trackRecorder.isRecording() ||
                debugController == null ||
                simulatedPosition == null) {
            return;
        }
        simulatedPosition = debugController.move(
                simulatedPosition,
                direction,
                5.0
        );
        boolean added = trackRecorder.addPoint(simulatedPosition);
        if (added) {
            updateTrackDisplay();
            if (googleMap != null) {
                googleMap.animateCamera(
                        CameraUpdateFactory.newLatLng(simulatedPosition)
                );
            }
        }
        if (txtDebugPosition != null) {
            txtDebugPosition.setText(String.format(
                    Locale.US,
                    "Lat: %.6f\nLng: %.6f",
                    simulatedPosition.latitude,
                    simulatedPosition.longitude
            ));
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        updateTrackDisplay();
    }

    private void updateTrackDisplay() {
        if (trackRecorder == null || trackRenderer == null) {
            return;
        }
        trackRenderer.updateTrack(
                trackRecorder.getPoints()
        );
        if (txtDistance != null) {
            boolean isKm = UserSettingsActivity.isKm(this);
            if (!isKm) {
                double distanceMiles = trackRecorder.getDistanceMiles();
                txtDistance.setText(String.format(
                        Locale.getDefault(),
                        "Distance: %.2f miles",
                        distanceMiles
                ));
            } else {
                double distanceKm = trackRecorder.getDistanceKm();
                txtDistance.setText(String.format(
                        Locale.getDefault(),
                        "Distance: %.2f km",
                        distanceKm
                ));
            }
        }
    }
    private void bindDebugButton(
            int buttonId,
            DebugLocationController.Direction direction) {
        View button = findViewById(buttonId);
        if (button == null) {
            Log.e(TAG, "Debug button missing: " + buttonId);
            return;
        }
        button.setOnClickListener(v ->
                moveDebugLocation(direction)
        );
    }
}