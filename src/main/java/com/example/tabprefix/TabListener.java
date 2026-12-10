package com.example.tabprefix;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.query.QueryOptions;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class TabListener implements Listener {
    private final TabConfig config;
    private final LuckPerms luckPerms;

    public TabListener(TabConfig config) {
        this.config = config;
        this.luckPerms = LuckPermsProvider.get();
    }

    public LuckPerms getLuckPerms() {
        return this.luckPerms;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        updateTabName(event.getPlayer());
    }

    public void updateTabName(Player player) {
        String prefix = getPlayerPrefix(player);
        String displayName = config.buildTabName(prefix, player.getName());
        player.setPlayerListName(displayName);
    }

    public String getPlayerPrefix(Player player) {
        try {
            User user = luckPerms.getUserManager().getUser(player.getUniqueId());
            if (user == null) return config.getDefaultPrefix();

            QueryOptions queryOptions = luckPerms.getContextManager().getQueryOptions(player);
            String prefix = user.getCachedData().getMetaData(queryOptions).getPrefix();

            if (prefix == null || prefix.trim().isEmpty()) {
                return config.getDefaultPrefix();
            }
            return ChatColor.translateAlternateColorCodes('&', prefix);
        } catch (Exception e) {
            return config.getDefaultPrefix();
        }
    }
}