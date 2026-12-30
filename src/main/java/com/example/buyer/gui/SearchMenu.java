package com.example.buyer.gui;

import com.example.buyer.config.BuyerConfig;
import com.example.buyer.config.CategoryConfig;
import com.example.buyer.config.ItemConfig;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SearchMenu {
    private static final int PAGE_SIZE = 45;

    public static void open(Player player, BuyerConfig config, String query, int page) {
        List<Match> matches = new ArrayList<>();
        String lower = query.toLowerCase();

        for (CategoryConfig cat : config.getCategories().values()) {
            for (ItemConfig item : cat.getItems().values()) {
                String name = item.getDisplayName().toLowerCase();
                String mat = item.getMaterial().name().toLowerCase();
                if (name.contains(lower) || mat.contains(lower)) {
                    matches.add(new Match(item, cat.getId()));
                }
            }
        }

        matches.sort(Comparator.comparingDouble(m -> m.item.getPrice()));

        int totalPages = Math.max(1, (int) Math.ceil(matches.size() / (double) PAGE_SIZE));
        page = Math.max(0, Math.min(page, totalPages - 1));

        String title = "§8Поиск: " + query + " §7(" + (page + 1) + "/" + totalPages + ")";
        BuyerHolder holder = new BuyerHolder(BuyerHolder.Type.SEARCH, null, query);
        holder.setPage(page);
        Inventory inv = Bukkit.createInventory(holder, 54, title);
        holder.setInventory(inv);

        int start = page * PAGE_SIZE;
        int end = Math.min(start
