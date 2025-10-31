package com.aidean.casinoplugin;

import org.bukkit.Material;

public class CaseItem {
    private final String name;
    private final Material material;
    private final double value;
    private final double dropChance;
    
    public CaseItem(String name, Material material, double value, double dropChance) {
        this.name = name;
        this.material = material;
        this.value = value;
        this.dropChance = dropChance;
    }
    
    public String getName() {
        return name;
    }
    
    public Material getMaterial() {
        return material;
    }
    
    public double getValue() {
        return value;
    }
    
    public double getDropChance() {
        return dropChance;
    }
}
