package com.example.shop;

import com.example.shop.config.ShopConfig;
import com.example.shop.economy.EconomyHook;
import com.example.shop.gui.CategoryMenu;
import com.example.shop.gui.SearchMenu;
import com.example.shop.listener.GuiListener;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

public class Shop extends JavaPlugin {
    private ShopConfig shopConfig;
    private EconomyHook economyHook;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        economyHook = new EconomyHook();
        if (!economyHook.setup(this)) {
            getLogger().severe("Vault экономика не найдена! Плагин отключён.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        shopConfig = new ShopConfig(getConfig());
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getCommand("buyer").setTabCompleter(new ShopTabCompleter(this));

        getLogger().info("Shop включён. Категорий: " + shopConfig.getCategories().size());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cТолько для игроков.");
            return true;
        }
        if (!player.hasPermission("buyer.use")) {
            player.sendMessage("§cНет прав.");
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!player.hasPermission("buyer.admin")) {
                player.sendMessage("§cНет прав.");
                return true;
            }
            reloadConfig();
            shopConfig = new ShopConfig(getConfig());
            player.sendMessage("§aКонфигурация перезагружена.");
            return true;
        }

        if (args.length >= 2 && args[0].equalsIgnoreCase("search")) {
            String query = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
            if (query.isBlank()) {
                player.sendMessage("§cУкажите название предмета: /buyer search <предмет>");
                return true;
            }
            SearchMenu.open(player, shopConfig, query, 0);
            return true;
        }

        CategoryMenu.open(player, shopConfig);
        return true;
    }

    public ShopConfig getShopConfig() { return shopConfig; }
    public EconomyHook getEconomyHook() { return economyHook; }
}
