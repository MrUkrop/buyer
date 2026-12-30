package com.example.buyer.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.LinkedHashMap;
import java.util.Map;

public class CategoryConfig {
    private final String id;
    private final int slot;
    private final String title;
    private final Material icon;
    private final String displayName;
    private final Map<Integer, ItemConfig> items = new LinkedHashMap<>();

    public CategoryConfig(String id, ConfigurationSection sec) {
        this.id = id;
        this.slot = sec.getInt("slot", 0);
        this.title = sec.getString("title", id);
        this.icon = Material.matchMaterial(sec.getString("icon", "STONE"));
        this.displayName = sec.getString("display-name", id);

        ConfigurationSection itemsSec = sec.getConfigurationSection("items");
        if (itemsSec != null) {
            for (String key : itemsSec.getKeys(false)) {
                try {
                    int itemSlot = Integer.parseInt(key);
                    ConfigurationSection itemSec = itemsSec.getConfigurationSection(key);
                    if (itemSec != null) {
                        items.put(itemSlot, new ItemConfig(itemSec));
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
    }

    public String getId() { return id; }
    public int getSlot() { return slot; }
    public String getTitle() { return title; }
    public Material getIcon() { return icon; }
    public String getDisplayName() { return displayName; }
    public Map<Integer, ItemConfig> getItems() { return items; }
}
