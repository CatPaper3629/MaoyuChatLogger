package com.maoyu.maoyuchatlogger.config;

import com.maoyu.maoyuchatlogger.MaoyuChatLogger;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ConfigManager {

    private final MaoyuChatLogger plugin;
    private FileConfiguration messagesConfig;
    private File messagesFile;

    private final Map<String, String> messages = new HashMap<>();

    public ConfigManager(MaoyuChatLogger plugin) {
        this.plugin = plugin;
    }

    public void loadConfigs() {
        loadMessages();
        plugin.getLogger().info("配置文件加载完成！");
    }

    private void loadMessages() {
        messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }

        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
        
        messages.clear();
        for (String key : messagesConfig.getKeys(false)) {
            messages.put(key, messagesConfig.getString(key));
        }
    }

    public void reloadMessages() {
        loadMessages();
    }

    public String getMessage(String key) {
        return messages.getOrDefault(key, key);
    }

    public String getMessage(String key, String... replacements) {
        String message = getMessage(key);
        for (int i = 0; i < replacements.length; i++) {
            message = message.replace("{" + i + "}", replacements[i]);
        }
        return message;
    }

    public boolean isLogPublicChat() {
        return plugin.getConfig().getBoolean("settings.log-public-chat", true);
    }

    public boolean isLogPrivateMessages() {
        return plugin.getConfig().getBoolean("settings.log-private-messages", true);
    }

    public boolean isLogCommands() {
        return plugin.getConfig().getBoolean("settings.log-commands", false);
    }

    public int getMaxLogDays() {
        return plugin.getConfig().getInt("settings.max-log-days", 30);
    }

    public boolean isAutoCleanup() {
        return plugin.getConfig().getBoolean("settings.auto-cleanup", true);
    }

    public int getQueryMaxResults() {
        return plugin.getConfig().getInt("query.max-results", 100);
    }

    public String getTimeFormat() {
        return plugin.getConfig().getString("query.time-format", "yyyy-MM-dd HH:mm:ss");
    }

    public String getDatabaseType() {
        return plugin.getConfig().getString("database.type", "mysql").toLowerCase();
    }

    public String getMySQLHost() {
        return plugin.getConfig().getString("database.mysql.host", "localhost");
    }

    public int getMySQLPort() {
        return plugin.getConfig().getInt("database.mysql.port", 3306);
    }

    public String getMySQLDatabase() {
        return plugin.getConfig().getString("database.mysql.database", "minecraft");
    }

    public String getMySQLUsername() {
        return plugin.getConfig().getString("database.mysql.username", "root");
    }

    public String getMySQLPassword() {
        return plugin.getConfig().getString("database.mysql.password", "");
    }

    public int getMySQLPoolSize() {
        return plugin.getConfig().getInt("database.mysql.pool-size", 10);
    }

    public String getSQLiteFile() {
        return plugin.getConfig().getString("database.sqlite.file", "plugins/MaoyuChatLogger/chat.db");
    }
}