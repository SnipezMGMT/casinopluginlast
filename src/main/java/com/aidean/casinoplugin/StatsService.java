package com.aidean.casinoplugin;

import java.util.UUID;

public class StatsService {
    private final PlayerDataService dataService;
    
    public StatsService(PlayerDataService dataService) {
        this.dataService = dataService;
    }
    
    public void recordWager(UUID uuid, double amount) {
        PlayerData data = dataService.getPlayerData(uuid);
        data.addWager(amount);
        dataService.savePlayerData(data);
    }
    
    public void recordWin(UUID uuid, double wagerAmount, double winAmount) {
        PlayerData data = dataService.getPlayerData(uuid);
        data.addWin(winAmount);
        dataService.savePlayerData(data);
    }
    
    public void recordLoss(UUID uuid, double lossAmount) {
        PlayerData data = dataService.getPlayerData(uuid);
        data.addLoss(lossAmount);
        dataService.savePlayerData(data);
    }
    
    public PlayerData getStats(UUID uuid) {
        return dataService.getPlayerData(uuid);
    }
}
