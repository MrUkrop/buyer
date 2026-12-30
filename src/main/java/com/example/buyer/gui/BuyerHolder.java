package com.example.buyer.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class BuyerHolder implements InventoryHolder {
    public enum Type { CATEGORY, ITEM, SEARCH }

    private final Type type;
    private final String categoryId;
    private final String searchQuery;
    private int page;
    private Inventory inventory;

    public BuyerHolder(Type type, String categoryId) {
        this(type, categoryId, null);
    }

    public BuyerHolder(Type type, String categoryId, String searchQuery) {
        this.type = type;
        this.categoryId = categoryId;
        this.searchQuery = searchQuery;
    }

    @Override
    public Inventory getInventory() { return inventory; }
    public void setInventory(Inventory inventory) { this.inventory = inventory; }
    public Type getType() { return type; }
    public String getCategoryId() { return categoryId; }
    public String getSearchQuery() { return searchQuery; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
}
