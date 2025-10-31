package com.aidean.casinoplugin;

import org.bukkit.entity.Player;

import java.util.UUID;

public class RakebackService {
    private final CasinoPlugin plugin;
    private final PlayerDataService dataService;
    private final ConfigManager configManager;
    
    public RakebackService(CasinoPlugin plugin, PlayerDataService dataService, ConfigManager configManager) {
        this.plugin = plugin;
        this.dataService = dataService;
        this.configManager = configManager;
    }
    
    public void recordLoss(UUID uuid, double lossAmount) {
        PlayerData data = dataService.getPlayerData(uuid);
        double rakeback = lossAmount * configManager.getRakebackRate();
        data.addRakeback(rakeback);
        dataService.savePlayerData(data);
    }
    
    public boolean canClaim(UUID uuid) {
        PlayerData data = dataService.getPlayerData(uuid);
        return data.canClaimRakeback(configManager.getRakebackCooldownHours()) && data.getRakebackBalance() > 0;
    }
    
    public double claimRakeback(Player player) {
        PlayerData data = dataService.getPlayerData(player.getUniqueId());
        
        if (!data.canClaimRakeback(configManager.getRakebackCooldownHours())) {
            long cooldownMillis = configManager.getRakebackCooldownHours() * 60L * 60L * 1000L;
            long timeLeft = cooldownMillis - (System.currentTimeMillis() - data.getLastRakebackClaim());
            long hoursLeft = timeLeft / (60 * 60 * 1000);
            player.sendMessage("§c§lRAKEBACK §7» §cYou must wait " + hoursLeft + " more hours!");
            return 0;
        }
        
        double amount = data.getRakebackBalance();
        if (amount <= 0) {
            player.sendMessage("§c§lRAKEBACK §7» §cYou have no rakeback to claim!");
            return 0;
        }
        
        plugin.getEconomy().depositPlayer(player, amount);
        data.claimRakeback();
        dataService.savePlayerData(data);
        
        player.sendMessage("§a§lRAKEBACK §7» §aYou claimed §6$" + String.format("%.2f", amount) + "§a!");
        return amount;
    }
    
    public double getRakebackBalance(UUID uuid) {
        return dataService.getPlayerData(uuid).getRakebackBalance();
    }
}
