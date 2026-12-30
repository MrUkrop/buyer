package com.example.buyer.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

public class ItemConfig {
    private final Material material;
    private final double price;
    private final String displayName;

    public ItemConfig(ConfigurationSection sec) {
        this.material = Material.matchMaterial(sec.getString("material", "STONE"));
        this.price = sec.getDouble("price", 1.0);
        this.displayName = sec.getString("display-name", material.name());
    }

    public Material getMaterial() { return material; }
    public double getPrice() { return price; }
    public String getDisplayName() { return displayName; }
}
