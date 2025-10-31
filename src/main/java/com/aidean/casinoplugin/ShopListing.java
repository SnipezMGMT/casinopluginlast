package com.aidean.casinoplugin;

import org.bukkit.inventory.ItemStack;
import java.util.UUID;

public class ShopListing {
    private final UUID sellerId;
    private final String sellerName;
    private final ItemStack item;
    private final double price;
    private final long listingTime;
    
    public ShopListing(UUID sellerId, String sellerName, ItemStack item, double price) {
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.item = item.clone();
        this.price = price;
        this.listingTime = System.currentTimeMillis();
    }
    
    public UUID getSellerId() {
        return sellerId;
    }
    
    public String getSellerName() {
        return sellerName;
    }
    
    public ItemStack getItem() {
        return item.clone();
    }
    
    public double getPrice() {
        return price;
    }
    
    public long getListingTime() {
        return listingTime;
    }
}
