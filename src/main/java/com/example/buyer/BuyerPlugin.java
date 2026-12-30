package com.example.buyer;

import com.example.buyer.config.BuyerConfig;
import com.example.buyer.economy.EconomyHook;
import com.example.buyer.gui.CategoryMenu;
import com.example.buyer.gui.SearchMenu;
import com.example.buyer.listener.GuiListener;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

public class BuyerPlugin extends JavaPlugin {
    private BuyerConfig buyerConfig;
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

        buyerConfig = new BuyerConfig(getConfig());
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getCommand("buyer").setTabCompleter(new BuyerTabCompleter(this));

        getLogger().info("BuyerPlugin включён. Категорий: " + buyerConfig.getCategories().size());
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
            buyerConfig = new BuyerConfig(getConfig());
            player.sendMessage("§aКонфигурация перезагружена.");
            return true;
        }

        if (args.length >= 2 && args[0].equalsIgnoreCase("search")) {
            String query = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
            if (query.isBlank()) {
                player.sendMessage("§cУкажите название предмета: /buyer search <предмет>");
                return true;
            }
            SearchMenu.open(player, buyerConfig, query, 0);
            return true;
        }

        CategoryMenu.open(player, buyerConfig);
        return true;
    }

    public BuyerConfig getBuyerConfig() { return buyerConfig; }
    public EconomyHook getEconomyHook() { return economyHook; }
}
