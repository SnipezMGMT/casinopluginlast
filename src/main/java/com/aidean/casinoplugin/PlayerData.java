package com.aidean.casinoplugin;

import java.util.UUID;

public class PlayerData {
    private final UUID uuid;
    private double totalWagered;
    private double totalWon;
    private double totalLost;
    private double rakebackBalance;
    private long lastRakebackClaim;
    
    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.totalWagered = 0;
        this.totalWon = 0;
        this.totalLost = 0;
        this.rakebackBalance = 0;
        this.lastRakebackClaim = 0;
    }
    
    public PlayerData(UUID uuid, double totalWagered, double totalWon, double totalLost, 
                     double rakebackBalance, long lastRakebackClaim) {
        this.uuid = uuid;
        this.totalWagered = totalWagered;
        this.totalWon = totalWon;
        this.totalLost = totalLost;
        this.rakebackBalance = rakebackBalance;
        this.lastRakebackClaim = lastRakebackClaim;
    }
    
    public UUID getUUID() {
        return uuid;
    }
    
    public double getTotalWagered() {
        return totalWagered;
    }
    
    public void addWager(double amount) {
        this.totalWagered += amount;
    }
    
    public double getTotalWon() {
        return totalWon;
    }
    
    public void addWin(double amount) {
        this.totalWon += amount;
    }
    
    public double getTotalLost() {
        return totalLost;
    }
    
    public void addLoss(double amount) {
        this.totalLost += amount;
    }
    
    public double getNetProfit() {
        return totalWon - totalLost;
    }
    
    public double getRakebackBalance() {
        return rakebackBalance;
    }
    
    public void addRakeback(double amount) {
        this.rakebackBalance += amount;
    }
    
    public void claimRakeback() {
        this.rakebackBalance = 0;
        this.lastRakebackClaim = System.currentTimeMillis();
    }
    
    public long getLastRakebackClaim() {
        return lastRakebackClaim;
    }
    
    public boolean canClaimRakeback(int cooldownHours) {
        long cooldownMillis = cooldownHours * 60L * 60L * 1000L;
        return System.currentTimeMillis() - lastRakebackClaim >= cooldownMillis;
    }
}
