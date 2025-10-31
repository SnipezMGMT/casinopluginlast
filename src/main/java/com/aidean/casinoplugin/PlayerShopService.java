package com.aidean.casinoplugin;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

public class PlayerShopService {
    private final CasinoPlugin plugin;
    private final ConfigManager configManager;
    private final Map<UUID, List<ShopListing>> playerListings;
    
    public PlayerShopService(CasinoPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.playerListings = new HashMap<>();
    }
    
    public boolean addListing(Player seller, ItemStack item, double price) {
        if (!configManager.isPlayerShopsEnabled()) {
            seller.sendMessage("§c§lSHOP §7» §cPlayer shops are currently disabled!");
            return false;
        }
        
        UUID sellerId = seller.getUniqueId();
        List<ShopListing> listings = playerListings.computeIfAbsent(sellerId, k -> new ArrayList<>());
        
        if (listings.size() >= configManager.getMaxItemsPerShop()) {
            seller.sendMessage("§c§lSHOP §7» §cYour shop is full! Max " + configManager.getMaxItemsPerShop() + " items.");
            return false;
        }
        
        double listingFee = configManager.getListingFee();
        if (plugin.getEconomy().getBalance(seller) < listingFee) {
            seller.sendMessage("§c§lSHOP §7» §cYou need §6$" + String.format("%.2f", listingFee) + " §cto list an item!");
            return false;
        }
        
        plugin.getEconomy().withdrawPlayer(seller, listingFee);
        ShopListing listing = new ShopListing(sellerId, seller.getName(), item, price);
        listings.add(listing);
        
        seller.sendMessage("§a§lSHOP §7» §aItem listed for §6$" + String.format("%.2f", price) + "§a!");
        seller.sendMessage("§7Listing fee: §6$" + String.format("%.2f", listingFee));
        return true;
    }
    
    public boolean removeListing(Player seller, int index) {
        UUID sellerId = seller.getUniqueId();
        List<ShopListing> listings = playerListings.get(sellerId);
        
        if (listings == null || index < 0 || index >= listings.size()) {
            seller.sendMessage("§c§lSHOP §7» §cInvalid listing!");
            return false;
        }
        
        ShopListing listing = listings.remove(index);
        seller.getInventory().addItem(listing.getItem());
        seller.sendMessage("§a§lSHOP §7» §aListing removed and item returned!");
        
        return true;
    }
    
    public boolean purchaseItem(Player buyer, UUID sellerId, int listingIndex) {
        List<ShopListing> listings = playerListings.get(sellerId);
        
        if (listings == null || listingIndex < 0 || listingIndex >= listings.size()) {
            buyer.sendMessage("§c§lSHOP §7» §cThat item is no longer available!");
            return false;
        }
        
        ShopListing listing = listings.get(listingIndex);
        
        if (buyer.getUniqueId().equals(sellerId)) {
            buyer.sendMessage("§c§lSHOP §7» §cYou can't buy from your own shop!");
            return false;
        }
        
        if (plugin.getEconomy().getBalance(buyer) < listing.getPrice()) {
            buyer.sendMessage("§c§lSHOP §7» §cYou need §6$" + String.format("%.2f", listing.getPrice()) + "§c!");
            return false;
        }
        
        plugin.getEconomy().withdrawPlayer(buyer, listing.getPrice());
        
        Player seller = plugin.getServer().getPlayer(sellerId);
        if (seller != null && seller.isOnline()) {
            plugin.getEconomy().depositPlayer(seller, listing.getPrice());
            seller.sendMessage("§a§lSHOP §7» §a" + buyer.getName() + " §abought your item for §6$" + 
                             String.format("%.2f", listing.getPrice()) + "§a!");
        } else {
            plugin.getEconomy().depositPlayer(plugin.getServer().getOfflinePlayer(sellerId), listing.getPrice());
        }
        
        buyer.getInventory().addItem(listing.getItem());
        listings.remove(listingIndex);
        
        buyer.sendMessage("§a§lSHOP §7» §aPurchased for §6$" + String.format("%.2f", listing.getPrice()) + "§a!");
        return true;
    }
    
    public List<ShopListing> getPlayerListings(UUID playerId) {
        return playerListings.getOrDefault(playerId, new ArrayList<>());
    }
    
    public List<ShopListing> getAllListings() {
        return playerListings.values().stream()
            .flatMap(List::stream)
            .sorted(Comparator.comparingLong(ShopListing::getListingTime).reversed())
            .collect(Collectors.toList());
    }
    
    public Map<String, List<ShopListing>> getShopsByPlayer() {
        Map<String, List<ShopListing>> shopMap = new HashMap<>();
        for (Map.Entry<UUID, List<ShopListing>> entry : playerListings.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                String playerName = entry.getValue().get(0).getSellerName();
                shopMap.put(playerName, entry.getValue());
            }
        }
        return shopMap;
    }
}
