package com.example.tabprefix;

import net.luckperms.api.event.user.UserDataRecalculateEvent;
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

        // ================= 核心逻辑：监听 LuckPerms 权限变更，自动执行全服刷新 =================
        tabListener.getLuckPerms().getEventBus().subscribe(this, UserDataRecalculateEvent.class, event -> {
            // LuckPerms 的事件在异步线程触发，必须切回主线程执行 Bukkit API
            Bukkit.getScheduler().runTask(this, () -> {
                // 遍历全服在线玩家，执行一遍 updateTabName（等同于执行了 /tabp update）
                for (Player player : Bukkit.getOnlinePlayers()) {
                    tabListener.updateTabName(player);
                }
            });
        });
        // ======================================================================================

        // 针对插件热重载或中途启用：延迟 1 tick 刷新在线玩家
        Bukkit.getScheduler().runTaskLater(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                tabListener.updateTabName(player);
            }
        }, 1L);

        getLogger().info("TabPrefixPlugin 已加载，已对接 LuckPerms，权限变更将自动触发全服 Tab 刷新！");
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