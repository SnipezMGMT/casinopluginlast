package com.aidean.casinoplugin;

import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;
import java.util.UUID;

public class Coinflip {
    private final UUID id;
    private final CasinoPlugin plugin;
    private final Player challenger;
    private final double bet;
    private Player opponent;
    private final long createdTime;
    private boolean active;
    
    public Coinflip(CasinoPlugin plugin, Player challenger, double bet) {
        this.id = UUID.randomUUID();
        this.plugin = plugin;
        this.challenger = challenger;
        this.bet = bet;
        this.createdTime = System.currentTimeMillis();
        this.active = true;
    }
    
    public void accept(Player accepter) {
        if (!active) {
            accepter.sendMessage("§cThis coinflip is no longer available!");
            return;
        }
        
        if (accepter.getUniqueId().equals(challenger.getUniqueId())) {
            accepter.sendMessage("§cYou cannot accept your own coinflip!");
            return;
        }
        
        EconomyResponse challengerResponse = plugin.getEconomy().withdrawPlayer(challenger, bet);
        if (!challengerResponse.transactionSuccess()) {
            challenger.sendMessage("§cCoinflip cancelled: Insufficient funds");
            accepter.sendMessage("§cChallenger has insufficient funds!");
            active = false;
            return;
        }
        
        EconomyResponse accepterResponse = plugin.getEconomy().withdrawPlayer(accepter, bet);
        if (!accepterResponse.transactionSuccess()) {
            plugin.getEconomy().depositPlayer(challenger, bet);
            accepter.sendMessage("§cInsufficient funds to accept coinflip!");
            active = false;
            return;
        }
        
        this.opponent = accepter;
        this.active = false;
        
        broadcastMessage("§e" + challenger.getName() + " §7vs §e" + accepter.getName());
        broadcastMessage("§7Flipping for §6$" + String.format("%.2f", bet * 2));
        
        new BukkitRunnable() {
            @Override
            public void run() {
                flip();
            }
        }.runTaskLater(plugin, 40L);
    }
    
    private void flip() {
        Random random = new Random();
        boolean challengerWins = random.nextBoolean();
        
        Player winner = challengerWins ? challenger : opponent;
        Player loser = challengerWins ? opponent : challenger;
        
        double totalPot = bet * 2;
        plugin.getEconomy().depositPlayer(winner, totalPot);
        
        String result = challengerWins ? "§aHEADS" : "§cTAILS";
        broadcastMessage("§6╔═══════════════╗");
        broadcastMessage("§6║   " + result + "   §6║");
        broadcastMessage("§6╚═══════════════╝");
        broadcastMessage("§e" + winner.getName() + " §awins §6$" + String.format("%.2f", bet) + "§a!");
        
        winner.sendMessage("§a§l✦ YOU WON THE COINFLIP!");
        loser.sendMessage("§c§lYou lost the coinflip!");
    }
    
    private void broadcastMessage(String message) {
        challenger.sendMessage(message);
        if (opponent != null) {
            opponent.sendMessage(message);
        }
    }
    
    public UUID getId() {
        return id;
    }
    
    public Player getChallenger() {
        return challenger;
    }
    
    public double getBet() {
        return bet;
    }
    
    public boolean isActive() {
        return active && (System.currentTimeMillis() - createdTime < 60000);
    }
    
    public void cancel() {
        active = false;
    }
}
