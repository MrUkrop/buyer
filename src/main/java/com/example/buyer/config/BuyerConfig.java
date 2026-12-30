package com.example.buyer.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.LinkedHashMap;
import java.util.Map;

public class BuyerConfig {
    private final String categoryTitle;
    private final int categorySize;
    private final String itemTitle;
    private final int itemSize;
    private final int backSlot;
    private final int prevSlot;
    private final int nextSlot;
    private final int pageInfoSlot;
    private final Map<String, CategoryConfig> categories = new LinkedHashMap<>();

    public BuyerConfig(FileConfiguration config) {
        this.categoryTitle = config.getString("category-menu.title", "§8Скупщик");
        this.categorySize = config.getInt("category-menu.size", 27);
        this.itemTitle = config.getString("item-menu.title", "§8Скупщик — %category%");
        this.itemSize = config.getInt("item-menu.size", 54);
        this.backSlot = config.getInt("item-menu.back-slot", 49);
        this.prevSlot = config.getInt("item-menu.prev-slot", 45);
        this.nextSlot = config.getInt("item-menu.next-slot", 48);
        this.pageInfoSlot = config.getInt("item-menu.page-info-slot", 53);

        ConfigurationSection cats = config.getConfigurationSection("categories");
        if (cats != null) {
            for (String key : cats.getKeys(false)) {
                ConfigurationSection sec = cats.getConfigurationSection(key);
                if (sec != null) {
                    categories.put(key, new CategoryConfig(key, sec));
                }
            }
        }
    }

    public String getCategoryTitle() { return categoryTitle; }
    public int getCategorySize() { return categorySize; }
    public String getItemTitle() { return itemTitle; }
    public int getItemSize() { return itemSize; }
    public int getBackSlot() { return backSlot; }
    public int getPrevSlot() { return prevSlot; }
    public int getNextSlot() { return nextSlot; }
    public int getPageInfoSlot() { return pageInfoSlot; }
    public Map<String, CategoryConfig> getCategories() { return categories; }
}
