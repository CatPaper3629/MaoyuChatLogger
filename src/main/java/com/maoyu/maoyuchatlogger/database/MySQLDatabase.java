package com.maoyu.maoyuchatlogger.database;

import com.maoyu.maoyuchatlogger.MaoyuChatLogger;
import com.maoyu.maoyuchatlogger.config.ConfigManager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLDatabase implements DatabaseConnection {

    private final MaoyuChatLogger plugin;
    private final ConfigManager configManager;
    private Connection connection;

    public MySQLDatabase(MaoyuChatLogger plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }

    @Override
    public void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            String url = "jdbc:mysql://" +
                    configManager.getMySQLHost() + ":" +
                    configManager.getMySQLPort() + "/" +
                    configManager.getMySQLDatabase() +
                    "?useSSL=false&autoReconnect=true&useUnicode=true&characterEncoding=utf8";
            
            connection = DriverManager.getConnection(
                    url,
                    configManager.getMySQLUsername(),
                    configManager.getMySQLPassword()
            );
            
            plugin.getLogger().info("MySQL 数据库连接成功！");
        } catch (ClassNotFoundException | SQLException e) {
            plugin.getLogger().severe("MySQL 数据库连接失败: " + e.getMessage());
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
                plugin.getLogger().info("MySQL 数据库连接已关闭。");
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("关闭 MySQL 数据库连接失败: " + e.getMessage());
        }
    }
}