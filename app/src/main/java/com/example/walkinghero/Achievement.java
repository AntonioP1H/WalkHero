package com.example.walkinghero;

public class Achievement {
    private String name;
    private String description;
    private String icon;
    private AchievementTier.AchievementTierEnum tier;

    public Achievement(String name, String description,
                       String icon, AchievementTier.AchievementTierEnum tier) {
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.tier = tier;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getIcon() { return icon; }
    public AchievementTier.AchievementTierEnum getTier() { return tier; }
}
