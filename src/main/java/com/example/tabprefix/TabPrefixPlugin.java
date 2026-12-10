package com.example.tabprefix;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class TabPrefixPlugin extends JavaPlugin {
    private TabConfig config;
    private TabListener tabListener;

    @Override
    public void onEnable() {
        config = new TabConfig();
        config.load(this);

        tabListener = new TabListener(config);
        getServer().getPluginManager().registerEvents(tabListener, this);

        Bukkit.getScheduler().runTaskLater(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                tabListener.updateTabName(player);
            }
        }, 1L);

        getLogger().info("TabPrefixPlugin 已加载，成功对接 LuckPerms！");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + "用法: /tabprefix <reload|update>");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            config.load(this);
            sender.sendMessage(ChatColor.GREEN + "[TabPrefix] 配置文件已重载！");
            return true;
        } else if (args[0].equalsIgnoreCase("update")) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                tabListener.updateTabName(player);
            }
            sender.sendMessage(ChatColor.GREEN + "[TabPrefix] 已手动刷新所有在线玩家的Tab列表！");
            return true;
        }

        sender.sendMessage(ChatColor.RED + "未知子指令。用法: /tabprefix <reload|update>");
        return true;
    }
}