package com.example.walkinghero;

import android.content.Intent;
import android.app.Activity;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.Group;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {
    private FrameLayout mainContentContainer;
    private View menuOverlay;
    private FloatingActionButton btnMainMenu;
    private Group mainMenuGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mainContentContainer = findViewById(R.id.mainContentContainer);
        menuOverlay = findViewById(R.id.menuOverlay);
        btnMainMenu = findViewById(R.id.btnMainMenu);
        mainMenuGroup = findViewById(R.id.mainMenuGroup);
        btnMainMenu.setOnClickListener(v -> openMenu());
        findViewById(R.id.btnCloseMenu).setOnClickListener(v -> closeMenu());
        menuOverlay.setOnClickListener(v -> closeMenu());
        /*
        setMenuItemClick(R.id.btnAchievements, AchievementActivity.class);
        setMenuItemClick(R.id.btnWeather, WeatherActivity.class);
        setMenuItemClick(R.id.btnHistory, HistoryActivity.class);
        setMenuItemClick(R.id.btnStartRoute, RouteActivity.class);
        setMenuItemClick(R.id.btnSettings, SettingsActivity.class);
        setMenuItemClick(R.id.btnAccount, AccountActivity.class);
         */

    }

    private void openMenu() {
        btnMainMenu.setVisibility(View.GONE);
        mainMenuGroup.setVisibility(View.VISIBLE);
        menuOverlay.setVisibility(View.VISIBLE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            mainContentContainer.setRenderEffect(
                    RenderEffect.createBlurEffect(
                            22f,
                            22f,
                            Shader.TileMode.CLAMP
                    )
            );
        }
    }

    private void closeMenu() {
        mainMenuGroup.setVisibility(View.GONE);
        menuOverlay.setVisibility(View.GONE);
        btnMainMenu.setVisibility(View.VISIBLE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            mainContentContainer.setRenderEffect(null);
        }
    }

    private void setMenuItemClick(int id, Class<? extends Activity> destination) {
        FloatingActionButton button = findViewById(id);
        button.setOnClickListener(v -> {
            closeMenu();
            Intent intent = new Intent(MainActivity.this, destination);
            startActivity(intent);
        });
    }

}
