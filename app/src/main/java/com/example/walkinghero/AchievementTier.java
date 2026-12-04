package com.example.walkinghero;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;
public class AchievementTier {
    public enum AchievementTierEnum {

        BRONZE(
                0xFFCD7F32,
                0xFF8C5524,
                0xFFFFF1E5
        ),

        SILVER(
                0xFFB8C0CC,
                0xFF697586,
                0xFFF0F3F6
        ),

        GOLD(
                0xFFFFC83D,
                0xFFB8860B,
                0xFFFFF7D6
        ),

        PLATINUM(
                0xFF69C7D5,
                0xFF258A9A,
                0xFFE5F8FA
        );

        public final int fillColor;
        public final int borderColor;
        public final int backgroundColor;

        AchievementTierEnum(int fillColor, int borderColor, int backgroundColor) {
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            this.backgroundColor = backgroundColor;
        }
    }

}
