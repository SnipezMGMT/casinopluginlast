package com.aidean.casinoplugin;

import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class Roulette {
    private final CasinoPlugin plugin;
    private final Player player;
    private final String betType;
    private final double bet;
    private final int betNumber;
    private final Random random;
    
    private static final Set<Integer> RED_NUMBERS = new HashSet<>(Arrays.asList(
        1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36
    ));
    
    public Roulette(CasinoPlugin plugin, Player player, String betType, double bet, int betNumber) {
        this.plugin = plugin;
        this.player = player;
        this.betType = betType;
        this.bet = bet;
        this.betNumber = betNumber;
        this.random = new Random();
    }
    
    public void spin() {
        EconomyResponse response = plugin.getEconomy().withdrawPlayer(player, bet);
        if (!response.transactionSuccess()) {
            player.sendMessage("§cFailed to place bet: " + response.errorMessage);
            return;
        }
        
        plugin.getSoundService().playBetSound(player);
        plugin.getStatsService().recordWager(player.getUniqueId(), bet);
        
        int result = random.nextInt(37);
        plugin.getGUIManager().openSpinningWheel(player, betType, bet, betNumber, result);
    }
    
    public void completeSpin(int result) {
        calculatePayout(result);
    }
    
    private void displayResult(int number) {
        String color = getNumberColor(number);
        player.sendMessage("§6╔════════════════╗");
        player.sendMessage("§6║  " + color + "  " + String.format("%2d", number) + "  " + color + "  §6║");
        player.sendMessage("§6╚════════════════╝");
    }
    
    private String getNumberColor(int number) {
        if (number == 0) return "§a●";
        if (RED_NUMBERS.contains(number)) return "§c●";
        return "§8●";
    }
    
    private void calculatePayout(int result) {
        boolean won = false;
        double multiplier = 0;
        
        switch (betType.toLowerCase()) {
            case "number":
                if (result == betNumber) {
                    won = true;
                    multiplier = 35;
                }
                break;
            case "red":
                if (RED_NUMBERS.contains(result)) {
                    won = true;
                    multiplier = 1;
                }
                break;
            case "black":
                if (result != 0 && !RED_NUMBERS.contains(result)) {
                    won = true;
                    multiplier = 1;
                }
                break;
            case "even":
                if (result != 0 && result % 2 == 0) {
                    won = true;
                    multiplier = 1;
                }
                break;
            case "odd":
                if (result % 2 == 1) {
                    won = true;
                    multiplier = 1;
                }
                break;
            case "low":
                if (result >= 1 && result <= 18) {
                    won = true;
                    multiplier = 1;
                }
                break;
            case "high":
                if (result >= 19 && result <= 36) {
                    won = true;
                    multiplier = 1;
                }
                break;
        }
        
        if (won) {
            double payout = bet * (multiplier + 1);
            double profit = payout - bet;
            plugin.getEconomy().depositPlayer(player, payout);
            plugin.getStatsService().recordWin(player.getUniqueId(), bet, profit);
            
            if (multiplier >= 5) {
                plugin.getSoundService().playBigWinSound(player);
            } else {
                plugin.getSoundService().playWinSound(player);
            }
            
            player.sendMessage("§6§l✦ WINNER!");
            player.sendMessage("§a§lYOU WIN: §e$" + String.format("%.2f", profit));
            player.sendMessage("§7(Multiplier: " + String.format("%.0fx", multiplier) + ")");
        } else {
            plugin.getStatsService().recordLoss(player.getUniqueId(), bet);
            plugin.getRakebackService().recordLoss(player.getUniqueId(), bet);
            plugin.getSoundService().playLossSound(player);
            
            player.sendMessage("§c§lSorry, you lost!");
            player.sendMessage("§c§lLOSS: §4-$" + String.format("%.2f", bet));
        }
    }
}
