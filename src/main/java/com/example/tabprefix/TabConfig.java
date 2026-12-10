package com.example.tabprefix;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class TabConfig {
    private String defaultPrefix;
    private String tabFormat;

    public void load(JavaPlugin plugin) {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();
        this.defaultPrefix = ChatColor.translateAlternateColorCodes('&',
                config.getString("default-prefix", "&7[玩家] "));
        this.tabFormat = config.getString("tab-format", "{prefix}&f{player}");
    }

    public String getDefaultPrefix() {
        return defaultPrefix;
    }

    public String buildTabName(String prefix, String playerName) {
        return ChatColor.translateAlternateColorCodes('&',
                tabFormat.replace("{prefix}", prefix).replace("{player}", playerName));
    }
}