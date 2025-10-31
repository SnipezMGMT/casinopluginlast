package com.aidean.casinoplugin;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LeaderboardService {
    private final CasinoPlugin plugin;
    private final PlayerDataService dataService;
    private List<LeaderboardEntry> topPlayers = new ArrayList<>();
    
    public LeaderboardService(CasinoPlugin plugin, PlayerDataService dataService) {
        this.plugin = plugin;
        this.dataService = dataService;
        refreshLeaderboard();
        startPeriodicRefresh();
    }
    
    private void startPeriodicRefresh() {
        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::refreshLeaderboard, 0L, 6000L);
    }
    
    public void refreshLeaderboard() {
        List<PlayerData> players = dataService.getTopPlayers(10);
        topPlayers.clear();
        
        for (PlayerData data : players) {
            OfflinePlayer player = Bukkit.getOfflinePlayer(data.getUUID());
            String name = player.getName() != null ? player.getName() : "Unknown";
            topPlayers.add(new LeaderboardEntry(name, data.getNetProfit(), data.getTotalWagered()));
        }
    }
    
    public List<LeaderboardEntry> getTopPlayers() {
        return new ArrayList<>(topPlayers);
    }
    
    public static class LeaderboardEntry {
        private final String playerName;
        private final double netProfit;
        private final double totalWagered;
        
        public LeaderboardEntry(String playerName, double netProfit, double totalWagered) {
            this.playerName = playerName;
            this.netProfit = netProfit;
            this.totalWagered = totalWagered;
        }
        
        public String getPlayerName() {
            return playerName;
        }
        
        public double getNetProfit() {
            return netProfit;
        }
        
        public double getTotalWagered() {
            return totalWagered;
        }
    }
}
