package com.example.shop.listener;

import com.example.shop.Shop;
import com.example.shop.config.ShopConfig;
import com.example.shop.config.CategoryConfig;
import com.example.shop.config.ItemConfig;
import com.example.shop.economy.EconomyHook;
import com.example.shop.gui.CategoryMenu;
import com.example.shop.gui.ItemMenu;
import com.example.shop.gui.SearchMenu;
import com.example.shop.gui.ShopHolder;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GuiListener implements Listener {
    private final Shop plugin;

    public GuiListener(Shop plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof ShopHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShopHolder holder)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (player.getGameMode() == GameMode.CREATIVE) {
            player.sendMessage("§cВ творческом режиме продажа запрещена.");
            return;
        }

        int slot = event.getRawSlot();
        if (slot < 0 || slot >= event.getInventory().getSize()) return;

        switch (holder.getType()) {
            case CATEGORY -> handleCategoryClick(player, holder, slot);
            case ITEM -> handleItemClick(player, holder, slot);
            case SEARCH -> handleSearchClick(player, holder, slot);
        }
    }

    private void handleCategoryClick(Player player, ShopHolder holder, int slot) {
        ShopConfig config = plugin.getShopConfig();
        for (CategoryConfig cat : config.getCategories().values()) {
            if (cat.getSlot() == slot) {
                ItemMenu.open(player, config, cat, 0);
                return;
            }
        }
    }

    private void handleItemClick(Player player, ShopHolder holder, int slot) {
        ShopConfig config = plugin.getShopConfig();
        CategoryConfig category = config.getCategories().get(holder.getCategoryId());
        if (category == null) return;

        if (slot == config.getBackSlot()) {
            CategoryMenu.open(player, config);
            return;
        }
        if (slot == config.getPrevSlot()) {
            ItemMenu.open(player, config, category, holder.getPage() - 1);
            return;
        }
        if (slot == config.getNextSlot()) {
            ItemMenu.open(player, config, category, holder.getPage() + 1);
            return;
        }
        if (slot == config.getPageInfoSlot()) return;

        if (slot >= 45) return;

        List<ItemConfig> sorted = new ArrayList<>(category.getItems().values());
        sorted.sort(Comparator.comparingDouble(ItemConfig::getPrice));
        int index = holder.getPage() * 45 + slot;
        if (index < 0 || index >= sorted.size()) return;

        sellItem(player, sorted.get(index));
    }

    private void handleSearchClick(Player player, ShopHolder holder, int slot) {
        ShopConfig config = plugin.getShopConfig();
        String query = holder.getSearchQuery();

        if (slot == 49) {
            CategoryMenu.open(player, config);
            return;
        }
        if (slot == 45) {
            SearchMenu.open(player, config, query, holder.getPage() - 1);
            return;
        }
        if (slot == 48) {
            SearchMenu.open(player, config, query, holder.getPage() + 1);
            return;
        }
        if (slot == 53 || slot >= 45) return;

        ItemStack clicked = eventInventoryItem(player, holder, slot);
        if (clicked == null) return;

        for (CategoryConfig cat : config.getCategories().values()) {
            for (ItemConfig item : cat.getItems().values()) {
                if (item.getMaterial() == clicked.getType()) {
                    sellItem(player, item);
                    return;
                }
            }
        }
    }

    private ItemStack eventInventoryItem(Player player, ShopHolder holder, int slot) {
        Inventory inv = holder.getInventory();
        if (inv == null) return null;
        return inv.getItem(slot);
    }

    private void sellItem(Player player, ItemConfig itemConfig) {
        Material material = itemConfig.getMaterial();
        Inventory inv = player.getInventory();

        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack != null && stack.getType() == material) {
                count += stack.getAmount();
            }
        }

        if (count == 0) {
            player.sendMessage("§cУ вас нет предмета для продажи.");
            return;
        }

        double total = count * itemConfig.getPrice();
        EconomyHook eco = plugin.getEconomyHook();
        if (!eco.deposit(player, total)) {
            player.sendMessage("§cОшибка зачисления монет. Предметы не списаны.");
            return;
        }

        int remaining = count;
        for (int i = 0; i < 36 && remaining > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack != null && stack.getType() == material) {
                int take = Math.min(stack.getAmount(), remaining);
                stack.setAmount(stack.getAmount() - take);
                remaining -= take;
                if (stack.getAmount() <= 0) {
                    inv.setItem(i, null);
                }
            }
        }

        player.sendMessage("§aПродано §e" + count + " шт. §aза §e" + total + " монет.");
    }
}
