package com.aidean.casinoplugin;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class CasinoPlugin extends JavaPlugin {
    private Economy economy;
    private ConfigManager configManager;
    private GUIManager guiManager;
    private PlayerDataService dataService;
    private BalanceDisplayService balanceDisplay;
    private RakebackService rakebackService;
    private StatsService statsService;
    private LeaderboardService leaderboardService;
    private SoundService soundService;
    private CaseBattleManager caseBattleManager;
    private PlayerShopService shopService;

    @Override
    public void onEnable() {
        if (!setupEconomy()) {
            getLogger().severe("Vault not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        configManager = new ConfigManager(this);
        dataService = new PlayerDataService(this);
        statsService = new StatsService(dataService);
        rakebackService = new RakebackService(this, dataService, configManager);
        leaderboardService = new LeaderboardService(this, dataService);
        balanceDisplay = new BalanceDisplayService(this);
        soundService = new SoundService();
        caseBattleManager = new CaseBattleManager(this);
        shopService = new PlayerShopService(this, configManager);
        
        guiManager = new GUIManager(this);
        getCommand("casino").setExecutor(new CasinoCommand(this, guiManager));
        getServer().getPluginManager().registerEvents(guiManager, this);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);

        getLogger().info("SnipezCasino v1.2 Enabled!");
        getLogger().info("Economy system connected: " + economy.getName());
        getLogger().info("All games available through /casino menu!");
        getLogger().info("New features: Stats, Leaderboards, Rakeback, Case Battles!");
    }

    @Override
    public void onDisable() {
        if (dataService != null) {
            dataService.close();
        }
        if (guiManager != null) {
            guiManager.getCoinflipManager().clearAll();
        }
        if (caseBattleManager != null) {
            caseBattleManager.clearAll();
        }
        getLogger().info("SnipezCasino Disabled!");
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        
        economy = rsp.getProvider();
        return economy != null;
    }

    public Economy getEconomy() {
        return economy;
    }
    
    public GUIManager getGUIManager() {
        return guiManager;
    }
    
    public PlayerDataService getDataService() {
        return dataService;
    }
    
    public BalanceDisplayService getBalanceDisplay() {
        return balanceDisplay;
    }
    
    public RakebackService getRakebackService() {
        return rakebackService;
    }
    
    public StatsService getStatsService() {
        return statsService;
    }
    
    public LeaderboardService getLeaderboardService() {
        return leaderboardService;
    }
    
    public SoundService getSoundService() {
        return soundService;
    }
    
    public CaseBattleManager getCaseBattleManager() {
        return caseBattleManager;
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public PlayerShopService getShopService() {
        return shopService;
    }
}
