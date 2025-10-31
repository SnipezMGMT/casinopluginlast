package com.aidean.casinoplugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class BalanceDisplayService {
    private final CasinoPlugin plugin;
    
    public BalanceDisplayService(CasinoPlugin plugin) {
        this.plugin = plugin;
        startBalanceUpdater();
    }
    
    private void startBalanceUpdater() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    updateBalanceDisplay(player);
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }
    
    public void updateBalanceDisplay(Player player) {
        double balance = plugin.getEconomy().getBalance(player);
        
        Component actionBar = Component.text()
            .append(Component.text("💰 Balance: ", NamedTextColor.GOLD, TextDecoration.BOLD))
            .append(Component.text("$" + String.format("%.2f", balance), NamedTextColor.GREEN))
            .build();
        
        player.sendActionBar(actionBar);
    }
}
