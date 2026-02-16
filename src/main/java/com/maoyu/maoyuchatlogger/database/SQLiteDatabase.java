package com.maoyu.maoyuchatlogger.database;

import com.maoyu.maoyuchatlogger.MaoyuChatLogger;
import com.maoyu.maoyuchatlogger.config.ConfigManager;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SQLiteDatabase implements DatabaseConnection {

    private final MaoyuChatLogger plugin;
    private final ConfigManager configManager;
    private Connection connection;

    public SQLiteDatabase(MaoyuChatLogger plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }

    @Override
    public void connect() {
        try {
            File dbFile = new File(configManager.getSQLiteFile());
            File parentDir = dbFile.getParentFile();
            
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();
            connection = DriverManager.getConnection(url);
            
            plugin.getLogger().info("SQLite 数据库连接成功！路径: " + dbFile.getAbsolutePath());
        } catch (SQLException e) {
            plugin.getLogger().severe("SQLite 数据库连接失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connect();
        }
        return connection;
    }

    @Override
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                plugin.getLogger().info("SQLite 数据库连接已关闭。");
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("关闭 SQLite 数据库连接失败: " + e.getMessage());
        }
    }
}