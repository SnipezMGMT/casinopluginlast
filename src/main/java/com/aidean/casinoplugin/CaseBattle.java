package com.aidean.casinoplugin;

import org.bukkit.entity.Player;

import java.util.*;

public class CaseBattle {
    private final UUID id;
    private final Player creator;
    private final String caseType;
    private final double cost;
    private final int slots;
    private final List<Player> participants;
    private final Map<Player, List<CaseItem>> results;
    private boolean started;
    
    public CaseBattle(Player creator, String caseType, double cost, int slots) {
        this.id = UUID.randomUUID();
        this.creator = creator;
        this.caseType = caseType;
        this.cost = cost;
        this.slots = slots;
        this.participants = new ArrayList<>();
        this.results = new HashMap<>();
        this.started = false;
        participants.add(creator);
    }
    
    public UUID getId() {
        return id;
    }
    
    public Player getCreator() {
        return creator;
    }
    
    public String getCaseType() {
        return caseType;
    }
    
    public double getCost() {
        return cost;
    }
    
    public int getSlots() {
        return slots;
    }
    
    public List<Player> getParticipants() {
        return new ArrayList<>(participants);
    }
    
    public boolean addParticipant(Player player) {
        if (participants.size() >= slots || started) {
            return false;
        }
        participants.add(player);
        return true;
    }
    
    public boolean isFull() {
        return participants.size() >= slots;
    }
    
    public boolean isStarted() {
        return started;
    }
    
    public void start() {
        this.started = true;
    }
    
    public void addResult(Player player, List<CaseItem> items) {
        results.put(player, items);
    }
    
    public Map<Player, List<CaseItem>> getResults() {
        return new HashMap<>(results);
    }
    
    public Player getWinner() {
        double highestValue = 0;
        Player winner = null;
        
        for (Map.Entry<Player, List<CaseItem>> entry : results.entrySet()) {
            double totalValue = entry.getValue().stream()
                .mapToDouble(CaseItem::getValue)
                .sum();
            
            if (totalValue > highestValue) {
                highestValue = totalValue;
                winner = entry.getKey();
            }
        }
        
        return winner;
    }
    
    public double getWinnerValue() {
        Player winner = getWinner();
        if (winner == null) return 0;
        
        return results.get(winner).stream()
            .mapToDouble(CaseItem::getValue)
            .sum();
    }
}
