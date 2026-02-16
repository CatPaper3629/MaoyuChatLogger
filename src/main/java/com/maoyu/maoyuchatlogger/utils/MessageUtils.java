package com.maoyu.maoyuchatlogger.utils;

import com.maoyu.maoyuchatlogger.MaoyuChatLogger;
import net.md_5.bungee.api.ChatColor;

public class MessageUtils {

    private final MaoyuChatLogger plugin;

    public MessageUtils(MaoyuChatLogger plugin) {
        this.plugin = plugin;
    }

    public String getMessage(String key) {
        return plugin.getConfigManager().getMessage(key);
    }

    public String getMessage(String key, String... replacements) {
        return plugin.getConfigManager().getMessage(key, replacements);
    }

    public String colorize(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}