package com.maoyu.maoyuchatlogger.listeners;

import com.maoyu.maoyuchatlogger.MaoyuChatLogger;
import com.maoyu.maoyuchatlogger.config.ConfigManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatListener implements Listener {

    private final MaoyuChatLogger plugin;
    private final ConfigManager configManager;

    public ChatListener(MaoyuChatLogger plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        if (!configManager.isLogPublicChat()) {
            return;
        }

        Player player = event.getPlayer();
        String message = event.getMessage();

        plugin.getDatabaseManager().logChat(
                player.getUniqueId(),
                player.getName(),
                message,
                "PUBLIC",
                plugin.getServer().getName(),
                player.getWorld().getName()
        );
    }
}