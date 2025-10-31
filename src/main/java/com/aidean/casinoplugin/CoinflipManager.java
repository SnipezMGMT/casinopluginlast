package com.aidean.casinoplugin;

import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CoinflipManager {
    private static final Map<UUID, Coinflip> activeFlips = new ConcurrentHashMap<>();
    private final CasinoPlugin plugin;
    
    public CoinflipManager(CasinoPlugin plugin) {
        this.plugin = plugin;
    }
    
    public Coinflip createChallenge(Player challenger, double bet) {
        cleanupExpired();
        
        Coinflip existing = getPlayerChallenge(challenger);
        if (existing != null) {
            challenger.sendMessage("§cYou already have an active coinflip! Cancel it first.");
            return null;
        }
        
        Coinflip flip = new Coinflip(plugin, challenger, bet);
        activeFlips.put(flip.getId(), flip);
        return flip;
    }
    
    public List<Coinflip> getActiveFlips() {
        cleanupExpired();
        List<Coinflip> active = new ArrayList<>();
        for (Coinflip flip : activeFlips.values()) {
            if (flip.isActive()) {
                active.add(flip);
            }
        }
        return active;
    }
    
    public Coinflip getFlip(UUID id) {
        return activeFlips.get(id);
    }
    
    public Coinflip getPlayerChallenge(Player player) {
        for (Coinflip flip : activeFlips.values()) {
            if (flip.getChallenger().getUniqueId().equals(player.getUniqueId()) && flip.isActive()) {
                return flip;
            }
        }
        return null;
    }
    
    public void cancelChallenge(Player player) {
        Coinflip flip = getPlayerChallenge(player);
        if (flip != null) {
            flip.cancel();
            activeFlips.remove(flip.getId());
            player.sendMessage("§eCoinflip challenge cancelled.");
        }
    }
    
    private void cleanupExpired() {
        activeFlips.entrySet().removeIf(entry -> !entry.getValue().isActive());
    }
    
    public void clearAll() {
        activeFlips.clear();
    }
}
