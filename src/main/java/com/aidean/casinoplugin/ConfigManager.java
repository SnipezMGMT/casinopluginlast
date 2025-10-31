package com.aidean.casinoplugin;

import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {
    private final CasinoPlugin plugin;
    private FileConfiguration config;
    
    public ConfigManager(CasinoPlugin plugin) {
        this.plugin = plugin;
        loadConfig();
    }
    
    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        config = plugin.getConfig();
    }
    
    public double getRakebackRate() {
        return config.getDouble("economy.rakeback-rate", 3.0) / 100.0;
    }
    
    public int getRakebackCooldownHours() {
        return config.getInt("economy.rakeback-cooldown-hours", 24);
    }
    
    public boolean isSoundEnabled() {
        return config.getBoolean("sounds.enabled", true);
    }
    
    public float getSoundVolume() {
        return (float) config.getDouble("sounds.volume", 1.0);
    }
    
    public double getBasicCasePrice() {
        return config.getDouble("case-battles.basic-case-price", 50.0);
    }
    
    public double getPremiumCasePrice() {
        return config.getDouble("case-battles.premium-case-price", 150.0);
    }
    
    public double getEliteCasePrice() {
        return config.getDouble("case-battles.elite-case-price", 500.0);
    }
    
    public int getLeaderboardRefreshInterval() {
        return config.getInt("leaderboard.refresh-interval-seconds", 300);
    }
    
    public int getLeaderboardDisplayCount() {
        return config.getInt("leaderboard.display-count", 10);
    }
    
    public boolean isBalanceDisplayEnabled() {
        return config.getBoolean("balance-display.enabled", true);
    }
    
    public int getBalanceDisplayUpdateInterval() {
        return config.getInt("balance-display.update-interval-seconds", 1);
    }
    
    public boolean isPlayerShopsEnabled() {
        return config.getBoolean("player-shops.enabled", true);
    }
    
    public int getMaxItemsPerShop() {
        return config.getInt("player-shops.max-items-per-shop", 27);
    }
    
    public double getListingFee() {
        return config.getDouble("player-shops.listing-fee", 10.0);
    }
}
