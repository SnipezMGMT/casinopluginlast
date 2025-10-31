package com.aidean.casinoplugin;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CaseBattleManager {
    private final CasinoPlugin plugin;
    private final Map<UUID, CaseBattle> activeBattles = new ConcurrentHashMap<>();
    private final Map<String, List<CaseItem>> caseDefinitions = new HashMap<>();
    
    public CaseBattleManager(CasinoPlugin plugin) {
        this.plugin = plugin;
        initializeCases();
    }
    
    private void initializeCases() {
        List<CaseItem> basicCase = new ArrayList<>();
        basicCase.add(new CaseItem("Coal Prize", Material.COAL, 5, 40.0));
        basicCase.add(new CaseItem("Iron Prize", Material.IRON_INGOT, 15, 30.0));
        basicCase.add(new CaseItem("Gold Prize", Material.GOLD_INGOT, 35, 20.0));
        basicCase.add(new CaseItem("Diamond Prize", Material.DIAMOND, 80, 8.0));
        basicCase.add(new CaseItem("Emerald Prize", Material.EMERALD, 150, 2.0));
        caseDefinitions.put("BASIC", basicCase);
        
        List<CaseItem> premiumCase = new ArrayList<>();
        premiumCase.add(new CaseItem("Iron Prize", Material.IRON_INGOT, 20, 35.0));
        premiumCase.add(new CaseItem("Gold Prize", Material.GOLD_INGOT, 50, 30.0));
        premiumCase.add(new CaseItem("Diamond Prize", Material.DIAMOND, 120, 20.0));
        premiumCase.add(new CaseItem("Emerald Prize", Material.EMERALD, 250, 10.0));
        premiumCase.add(new CaseItem("Netherite Prize", Material.NETHERITE_INGOT, 500, 5.0));
        caseDefinitions.put("PREMIUM", premiumCase);
        
        List<CaseItem> eliteCase = new ArrayList<>();
        eliteCase.add(new CaseItem("Gold Prize", Material.GOLD_INGOT, 100, 30.0));
        eliteCase.add(new CaseItem("Diamond Prize", Material.DIAMOND, 200, 25.0));
        eliteCase.add(new CaseItem("Emerald Prize", Material.EMERALD, 400, 20.0));
        eliteCase.add(new CaseItem("Netherite Prize", Material.NETHERITE_INGOT, 750, 15.0));
        eliteCase.add(new CaseItem("Nether Star Prize", Material.NETHER_STAR, 1500, 10.0));
        caseDefinitions.put("ELITE", eliteCase);
    }
    
    public double getCaseCost(String caseType) {
        switch (caseType) {
            case "BASIC": return 50.0;
            case "PREMIUM": return 150.0;
            case "ELITE": return 500.0;
            default: return 50.0;
        }
    }
    
    public CaseBattle createBattle(Player creator, String caseType, int slots) {
        CaseBattle battle = new CaseBattle(creator, caseType, getCaseCost(caseType), slots);
        activeBattles.put(battle.getId(), battle);
        
        Bukkit.broadcastMessage("§6§l⚔ CASE BATTLE §7» §e" + creator.getName() + 
            " §7created a §6" + caseType + " §7case battle! §a/casino §7to join!");
        
        return battle;
    }
    
    public boolean joinBattle(UUID battleId, Player player) {
        CaseBattle battle = activeBattles.get(battleId);
        if (battle == null) return false;
        
        double cost = battle.getCost();
        if (plugin.getEconomy().getBalance(player) < cost) {
            player.sendMessage("§c§lCASE BATTLE §7» §cYou need §6$" + String.format("%.2f", cost) + "§c!");
            return false;
        }
        
        if (!battle.addParticipant(player)) {
            player.sendMessage("§c§lCASE BATTLE §7» §cThis battle is full or already started!");
            return false;
        }
        
        plugin.getEconomy().withdrawPlayer(player, cost);
        
        for (Player p : battle.getParticipants()) {
            p.sendMessage("§a§l✓ §e" + player.getName() + " §7joined the battle! §a(" + 
                battle.getParticipants().size() + "/" + battle.getSlots() + ")");
        }
        
        if (battle.isFull()) {
            startBattle(battle);
        }
        
        return true;
    }
    
    private void startBattle(CaseBattle battle) {
        battle.start();
        
        for (Player p : battle.getParticipants()) {
            p.sendMessage("§6§l⚔ CASE BATTLE STARTING! §6§l⚔");
        }
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            openCase(battle);
        }, 40L);
    }
    
    private void openCase(CaseBattle battle) {
        List<CaseItem> availableItems = caseDefinitions.get(battle.getCaseType());
        Random random = new Random();
        
        for (Player player : battle.getParticipants()) {
            List<CaseItem> wonItems = new ArrayList<>();
            
            for (int i = 0; i < 3; i++) {
                CaseItem item = rollItem(availableItems, random);
                wonItems.add(item);
            }
            
            battle.addResult(player, wonItems);
            
            StringBuilder message = new StringBuilder("§6§lYour Items: ");
            for (CaseItem item : wonItems) {
                message.append("§e").append(item.getName()).append(" §7($").append(String.format("%.0f", item.getValue())).append(") ");
            }
            player.sendMessage(message.toString());
        }
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            finishBattle(battle);
        }, 60L);
    }
    
    private CaseItem rollItem(List<CaseItem> items, Random random) {
        double totalChance = items.stream().mapToDouble(CaseItem::getDropChance).sum();
        double roll = random.nextDouble() * totalChance;
        
        double current = 0;
        for (CaseItem item : items) {
            current += item.getDropChance();
            if (roll <= current) {
                return item;
            }
        }
        
        return items.get(0);
    }
    
    private void finishBattle(CaseBattle battle) {
        Player winner = battle.getWinner();
        double winValue = battle.getWinnerValue();
        
        for (Player p : battle.getParticipants()) {
            p.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━");
            p.sendMessage("§6§l        CASE BATTLE RESULTS");
            p.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━");
            
            for (Player participant : battle.getParticipants()) {
                List<CaseItem> items = battle.getResults().get(participant);
                double totalValue = items.stream().mapToDouble(CaseItem::getValue).sum();
                
                String prefix = participant.equals(winner) ? "§a§l👑 WINNER " : "§7";
                p.sendMessage(prefix + participant.getName() + " §7- §6$" + String.format("%.2f", totalValue));
            }
            
            p.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━");
        }
        
        if (winner != null) {
            double payout = winValue * 0.9;
            plugin.getEconomy().depositPlayer(winner, payout);
            winner.sendMessage("§a§lYou won §6$" + String.format("%.2f", payout) + "§a!");
        }
        
        activeBattles.remove(battle.getId());
    }
    
    public List<CaseBattle> getActiveBattles() {
        return new ArrayList<>(activeBattles.values());
    }
    
    public void clearAll() {
        activeBattles.clear();
    }
}
