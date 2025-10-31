package com.aidean.casinoplugin;

import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class Slots {
    private final CasinoPlugin plugin;
    private final Player player;
    private final double bet;
    private final Random random;
    private final GUIManager guiManager;
    
    private static final Map<Material, Double> SYMBOL_MULTIPLIERS = new HashMap<>();
    
    static {
        SYMBOL_MULTIPLIERS.put(Material.DIAMOND, 10.0);
        SYMBOL_MULTIPLIERS.put(Material.EMERALD, 7.0);
        SYMBOL_MULTIPLIERS.put(Material.GOLD_INGOT, 5.0);
        SYMBOL_MULTIPLIERS.put(Material.IRON_INGOT, 3.0);
        SYMBOL_MULTIPLIERS.put(Material.REDSTONE, 2.0);
        SYMBOL_MULTIPLIERS.put(Material.COAL, 1.5);
    }
    
    private static final Material[] SYMBOLS = {
        Material.DIAMOND,
        Material.EMERALD, Material.EMERALD,
        Material.GOLD_INGOT, Material.GOLD_INGOT, Material.GOLD_INGOT,
        Material.IRON_INGOT, Material.IRON_INGOT, Material.IRON_INGOT, Material.IRON_INGOT,
        Material.REDSTONE, Material.REDSTONE, Material.REDSTONE, Material.REDSTONE, Material.REDSTONE,
        Material.COAL, Material.COAL, Material.COAL, Material.COAL, Material.COAL, Material.COAL
    };
    
    public Slots(CasinoPlugin plugin, Player player, double bet, GUIManager guiManager) {
        this.plugin = plugin;
        this.player = player;
        this.bet = bet;
        this.random = new Random();
        this.guiManager = guiManager;
    }
    
    public void spin() {
        EconomyResponse response = plugin.getEconomy().withdrawPlayer(player, bet);
        if (!response.transactionSuccess()) {
            player.sendMessage("§cFailed to place bet: " + response.errorMessage);
            plugin.getSoundService().playLossSound(player);
            return;
        }
        
        plugin.getStatsService().recordWager(player.getUniqueId(), bet);
        plugin.getSoundService().playBetSound(player);
        
        player.sendMessage("§e§l=== SLOTS ===");
        player.sendMessage("§aBet placed: $" + String.format("%.2f", bet));
        
        Material[] reels = new Material[3];
        guiManager.openSlotsGUI(player, bet);
        
        new BukkitRunnable() {
            int ticks = 0;
            
            @Override
            public void run() {
                if (ticks < 3) {
                    Material randomSymbol = SYMBOLS[random.nextInt(SYMBOLS.length)];
                    reels[ticks] = randomSymbol;
                    guiManager.updateSlotsGUI(player, reels, bet, false);
                    plugin.getSoundService().playSpinSound(player);
                    ticks++;
                } else {
                    this.cancel();
                    guiManager.updateSlotsGUI(player, reels, bet, true);
                    displayResult(reels);
                    calculatePayout(reels);
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }
    
    private void displayResult(Material[] reels) {
        player.sendMessage("§6╔═══════════════╗");
        player.sendMessage("§6║ " + getSymbolDisplay(reels[0]) + " §6│ " + getSymbolDisplay(reels[1]) + " §6│ " + getSymbolDisplay(reels[2]) + " §6║");
        player.sendMessage("§6╚═══════════════╝");
    }
    
    private String getSymbolDisplay(Material material) {
        return switch (material) {
            case DIAMOND -> "§b◆";
            case EMERALD -> "§a◆";
            case GOLD_INGOT -> "§6●";
            case IRON_INGOT -> "§7●";
            case REDSTONE -> "§c■";
            case COAL -> "§8■";
            default -> "§f?";
        };
    }
    
    private void calculatePayout(Material[] reels) {
        if (reels[0] == reels[1] && reels[1] == reels[2]) {
            double multiplier = SYMBOL_MULTIPLIERS.get(reels[0]);
            double payout = bet * (multiplier + 1);
            double winAmount = payout - bet;
            
            plugin.getEconomy().depositPlayer(player, payout);
            plugin.getStatsService().recordWin(player.getUniqueId(), bet, payout);
            
            if (multiplier >= 7.0) {
                plugin.getSoundService().playBigWinSound(player);
            } else {
                plugin.getSoundService().playWinSound(player);
            }
            
            player.sendMessage("§6§l✦ JACKPOT! All " + reels[0].name() + "s!");
            player.sendMessage("§a§lYOU WIN: §e$" + String.format("%.2f", winAmount));
            player.sendMessage("§7(Multiplier: " + String.format("%.1fx", multiplier) + ")");
        } else if (reels[0] == reels[1] || reels[1] == reels[2] || reels[0] == reels[2]) {
            double smallPayout = bet * 1.5;
            double winAmount = smallPayout - bet;
            
            plugin.getEconomy().depositPlayer(player, smallPayout);
            plugin.getStatsService().recordWin(player.getUniqueId(), bet, smallPayout);
            plugin.getSoundService().playWinSound(player);
            
            player.sendMessage("§e§lPair! Small win!");
            player.sendMessage("§a§lYOU WIN: §e$" + String.format("%.2f", winAmount));
        } else {
            plugin.getStatsService().recordLoss(player.getUniqueId(), bet);
            plugin.getRakebackService().recordLoss(player.getUniqueId(), bet);
            plugin.getSoundService().playLossSound(player);
            
            player.sendMessage("§c§lNo match. Try again!");
            player.sendMessage("§c§lLOSS: §4-$" + String.format("%.2f", bet));
        }
    }
}
