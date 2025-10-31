package com.aidean.casinoplugin;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerListener implements Listener {
    private final CasinoPlugin plugin;
    
    public PlayerListener(CasinoPlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getDataService().loadPlayerData(player.getUniqueId()).thenAccept(data -> {
            plugin.getLogger().info("Loaded data for " + player.getName());
        });
    }
}
