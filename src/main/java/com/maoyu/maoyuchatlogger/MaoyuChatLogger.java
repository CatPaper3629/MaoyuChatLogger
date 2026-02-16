package com.maoyu.maoyuchatlogger;

import com.maoyu.maoyuchatlogger.commands.CommandManager;
import com.maoyu.maoyuchatlogger.config.ConfigManager;
import com.maoyu.maoyuchatlogger.database.DatabaseManager;
import com.maoyu.maoyuchatlogger.listeners.ChatListener;
import org.bukkit.plugin.java.JavaPlugin;

public class MaoyuChatLogger extends JavaPlugin {

    private static MaoyuChatLogger instance;
    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private CommandManager commandManager;

    @Override
    public void onEnable() {
        instance = this;

        getLogger().info("=================================");
        getLogger().info("  MaoyuChatLogger v" + getDescription().getVersion());
        getLogger().info("  正在启动...");
        getLogger().info("=================================");

        try {
            saveDefaultConfig();
            
            configManager = new ConfigManager(this);
            configManager.loadConfigs();
            
            databaseManager = new DatabaseManager(this);
            databaseManager.initialize();
            
            commandManager = new CommandManager(this);
            
            getServer().getPluginManager().registerEvents(new ChatListener(this), this);

            getLogger().info("插件启动成功！");
        } catch (Exception e) {
            getLogger().severe("插件启动失败: " + e.getMessage());
            e.printStackTrace();
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        getLogger().info("正在关闭 MaoyuChatLogger...");
        
        if (databaseManager != null) {
            databaseManager.close();
        }
        
        getLogger().info("插件已关闭。");
    }

    public static MaoyuChatLogger getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public CommandManager getCommandManager() {
        return commandManager;
    }

    public void reload() {
        getLogger().info("正在重载插件...");
        
        reloadConfig();
        configManager.loadConfigs();
        
        databaseManager.reconnect();
        
        getLogger().info("插件重载完成！");
    }
}