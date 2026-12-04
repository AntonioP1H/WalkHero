package com.example.walkinghero;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AchievementActivity extends AppCompatActivity {

    private LinearLayout achievementsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achievement);

        achievementsContainer = findViewById(R.id.achievementsContainer);

        addAchievement(new Achievement(
                "Slowpoke",
                "Maintain a slower-than-average pace per km.",
                "🐢",
                AchievementTier.AchievementTierEnum.BRONZE
        ));

        addAchievement(new Achievement(
                "Speedy",
                "Maintain a faster-than-average running pace.",
                "⚡",
                AchievementTier.AchievementTierEnum.GOLD
        ));

        addAchievement(new Achievement(
                "Group Leader",
                "Create and lead a group activity.",
                "👑",
                AchievementTier.AchievementTierEnum.SILVER
        ));

        addAchievement(new Achievement(
                "Group Member",
                "Participate in group activities.",
                "👥",
                AchievementTier.AchievementTierEnum.BRONZE
        ));

        addAchievement(new Achievement(
                "Bad Weather Runner",
                "Complete activities during bad weather.",
                "🌧️",
                AchievementTier.AchievementTierEnum.PLATINUM
        ));

        addAchievement(new Achievement(
                "Good Weather Runner",
                "Complete activities during good weather.",
                "☀️",
                AchievementTier.AchievementTierEnum.GOLD
        ));
    }

    private void addAchievement(Achievement achievement) {

        View itemView = getLayoutInflater().inflate(
                R.layout.item_achievement,
                achievementsContainer,
                false
        );

        TextView badgeIcon = itemView.findViewById(R.id.badgeIcon);
        TextView title = itemView.findViewById(R.id.achievementTitle);
        TextView description = itemView.findViewById(R.id.achievementDescription);
        TextView tierLabel = itemView.findViewById(R.id.achievementTier);

        badgeIcon.setText(achievement.getIcon());
        title.setText(achievement.getName());
        description.setText(achievement.getDescription());

        setAchievementTier(badgeIcon, tierLabel, achievement.getTier());

        achievementsContainer.addView(itemView);
    }

    private void setAchievementTier(
            TextView badgeIcon,
            TextView tierLabel,
            AchievementTier.AchievementTierEnum tier) {

        GradientDrawable badgeBackground =
                (GradientDrawable) badgeIcon.getBackground().mutate();

        badgeBackground.setColor(tier.fillColor);
        badgeBackground.setStroke(dp(3), tier.borderColor);

        GradientDrawable pillBackground =
                (GradientDrawable) tierLabel.getBackground().mutate();

        pillBackground.setColor(tier.backgroundColor);
        pillBackground.setStroke(dp(1), tier.borderColor);

        tierLabel.setText(tier.name());
        tierLabel.setTextColor(tier.borderColor);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}