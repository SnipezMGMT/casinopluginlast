package com.aidean.casinoplugin;

import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class Keno {
    private final CasinoPlugin plugin;
    private final Player player;
    private final double bet;
    private final Set<Integer> playerNumbers;
    private final Random random;
    
    private static final Map<Integer, Double> PAYOUT_TABLE = new HashMap<>();
    
    static {
        PAYOUT_TABLE.put(0, 0.0);
        PAYOUT_TABLE.put(1, 0.0);
        PAYOUT_TABLE.put(2, 0.5);
        PAYOUT_TABLE.put(3, 1.0);
        PAYOUT_TABLE.put(4, 2.0);
        PAYOUT_TABLE.put(5, 5.0);
        PAYOUT_TABLE.put(6, 10.0);
        PAYOUT_TABLE.put(7, 25.0);
        PAYOUT_TABLE.put(8, 50.0);
        PAYOUT_TABLE.put(9, 100.0);
        PAYOUT_TABLE.put(10, 250.0);
    }
    
    public Keno(CasinoPlugin plugin, Player player, double bet, Set<Integer> playerNumbers) {
        this.plugin = plugin;
        this.player = player;
        this.bet = bet;
        this.playerNumbers = playerNumbers;
        this.random = new Random();
    }
    
    public void draw() {
        if (playerNumbers.isEmpty() || playerNumbers.size() > 10) {
            player.sendMessage("§cYou must select between 1 and 10 numbers!");
            return;
        }
        
        EconomyResponse response = plugin.getEconomy().withdrawPlayer(player, bet);
        if (!response.transactionSuccess()) {
            player.sendMessage("§cFailed to place bet: " + response.errorMessage);
            return;
        }
        
        player.sendMessage("§e§l=== KENO ===");
        player.sendMessage("§aBet placed: $" + String.format("%.2f", bet));
        player.sendMessage("§7Your numbers: " + formatNumbers(playerNumbers));
        player.sendMessage("§7Drawing 20 numbers...");
        
        new BukkitRunnable() {
            @Override
            public void run() {
                Set<Integer> drawnNumbers = drawNumbers(20);
                displayResults(drawnNumbers);
                calculatePayout(drawnNumbers);
            }
        }.runTaskLater(plugin, 40L);
    }
    
    private Set<Integer> drawNumbers(int count) {
        Set<Integer> drawn = new HashSet<>();
        List<Integer> pool = new ArrayList<>();
        for (int i = 1; i <= 80; i++) {
            pool.add(i);
        }
        Collections.shuffle(pool);
        for (int i = 0; i < count; i++) {
            drawn.add(pool.get(i));
        }
        return drawn;
    }
    
    private void displayResults(Set<Integer> drawnNumbers) {
        player.sendMessage("§6Drawn: " + formatNumbers(drawnNumbers));
        
        Set<Integer> matches = new HashSet<>(playerNumbers);
        matches.retainAll(drawnNumbers);
        
        if (!matches.isEmpty()) {
            player.sendMessage("§a§lMatches: " + formatNumbers(matches));
        } else {
            player.sendMessage("§cNo matches");
        }
    }
    
    private String formatNumbers(Set<Integer> numbers) {
        List<Integer> sorted = new ArrayList<>(numbers);
        Collections.sort(sorted);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(sorted.size(), 20); i++) {
            if (i > 0) sb.append(", ");
            sb.append(sorted.get(i));
        }
        if (sorted.size() > 20) {
            sb.append("...");
        }
        return sb.toString();
    }
    
    private void calculatePayout(Set<Integer> drawnNumbers) {
        Set<Integer> matches = new HashSet<>(playerNumbers);
        matches.retainAll(drawnNumbers);
        
        int matchCount = matches.size();
        double multiplier = PAYOUT_TABLE.getOrDefault(matchCount, 0.0);
        
        if (multiplier > 0) {
            double payout = bet * (multiplier + 1);
            plugin.getEconomy().depositPlayer(player, payout);
            player.sendMessage("§6§l✦ " + matchCount + " MATCHES!");
            player.sendMessage("§a§lYOU WIN: §e$" + String.format("%.2f", payout - bet));
            player.sendMessage("§7(Multiplier: " + String.format("%.0fx", multiplier) + ")");
        } else {
            player.sendMessage("§c§lNot enough matches!");
            player.sendMessage("§c§lLOSS: §4-$" + String.format("%.2f", bet));
        }
    }
}
