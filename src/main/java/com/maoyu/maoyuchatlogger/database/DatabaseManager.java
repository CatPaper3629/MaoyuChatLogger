package com.maoyu.maoyuchatlogger.database;

import com.maoyu.maoyuchatlogger.MaoyuChatLogger;
import com.maoyu.maoyuchatlogger.config.ConfigManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DatabaseManager {

    private final MaoyuChatLogger plugin;
    private final ConfigManager configManager;
    private DatabaseConnection databaseConnection;

    public DatabaseManager(MaoyuChatLogger plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }

    public void initialize() {
        String type = configManager.getDatabaseType();
        
        plugin.getLogger().info("正在初始化数据库连接... (类型: " + type + ")");
        
        switch (type.toLowerCase()) {
            case "mysql":
                databaseConnection = new MySQLDatabase(plugin);
                break;
            case "sqlite":
                databaseConnection = new SQLiteDatabase(plugin);
                break;
            default:
                plugin.getLogger().warning("未知的数据库类型: " + type + "，使用 SQLite 作为默认");
                databaseConnection = new SQLiteDatabase(plugin);
        }
        
        databaseConnection.connect();
        createTables();
    }

    public void reconnect() {
        plugin.getLogger().info("正在重新连接数据库...");
        
        if (databaseConnection != null) {
            databaseConnection.close();
        }
        
        initialize();
    }

    public void close() {
        if (databaseConnection != null) {
            databaseConnection.close();
        }
    }

    private void createTables() {
        String sql = "CREATE TABLE IF NOT EXISTS chat_logs (" +
                "id INTEGER PRIMARY KEY " + (configManager.getDatabaseType().equals("mysql") ? "AUTO_INCREMENT" : "AUTOINCREMENT") + "," +
                "player_uuid VARCHAR(36) NOT NULL," +
                "player_name VARCHAR(32) NOT NULL," +
                "message TEXT NOT NULL," +
                "chat_type VARCHAR(20) DEFAULT 'PUBLIC'," +
                "server_name VARCHAR(64)," +
                "world_name VARCHAR(64)," +
                "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
            plugin.getLogger().info("数据库表创建成功！");
        } catch (SQLException e) {
            plugin.getLogger().severe("创建数据库表失败: " + e.getMessage());
            e.printStackTrace();
        }

        if (configManager.getDatabaseType().equals("mysql")) {
            String indexSql1 = "CREATE INDEX IF NOT EXISTS idx_player ON chat_logs(player_uuid)";
            String indexSql2 = "CREATE INDEX IF NOT EXISTS idx_time ON chat_logs(timestamp)";
            
            try (Connection conn = databaseConnection.getConnection();
                 PreparedStatement stmt1 = conn.prepareStatement(indexSql1);
                 PreparedStatement stmt2 = conn.prepareStatement(indexSql2)) {
                stmt1.executeUpdate();
                stmt2.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().warning("创建索引失败: " + e.getMessage());
            }
        }
    }

    public boolean logChat(UUID playerUuid, String playerName, String message, String chatType, String serverName, String worldName) {
        String sql = "INSERT INTO chat_logs (player_uuid, player_name, message, chat_type, server_name, world_name) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, playerUuid.toString());
            stmt.setString(2, playerName);
            stmt.setString(3, message);
            stmt.setString(4, chatType);
            stmt.setString(5, serverName);
            stmt.setString(6, worldName);
            
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            plugin.getLogger().warning("记录聊天失败: " + e.getMessage());
            return false;
        }
    }

    public List<ChatLog> queryChatLogs(String playerName, int limit) {
        String sql = "SELECT player_uuid, player_name, message, chat_type, server_name, world_name, timestamp FROM chat_logs " +
                "WHERE player_name LIKE ? ORDER BY timestamp DESC LIMIT ?";

        List<ChatLog> logs = new ArrayList<>();

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + playerName + "%");
            stmt.setInt(2, limit);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                ChatLog log = new ChatLog();
                log.setPlayerUuid(UUID.fromString(rs.getString("player_uuid")));
                log.setPlayerName(rs.getString("player_name"));
                log.setMessage(rs.getString("message"));
                log.setChatType(rs.getString("chat_type"));
                log.setServerName(rs.getString("server_name"));
                log.setWorldName(rs.getString("world_name"));
                log.setTimestamp(rs.getTimestamp("timestamp"));
                logs.add(log);
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("查询聊天记录失败: " + e.getMessage());
        }

        return logs;
    }

    public long getTotalLogCount() {
        String sql = "SELECT COUNT(*) as count FROM chat_logs";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getLong("count");
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("获取记录总数失败: " + e.getMessage());
        }

        return 0;
    }

    public long getPlayerLogCount(UUID playerUuid) {
        String sql = "SELECT COUNT(*) as count FROM chat_logs WHERE player_uuid = ?";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, playerUuid.toString());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getLong("count");
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("获取玩家记录数失败: " + e.getMessage());
        }

        return 0;
    }

    public static class ChatLog {
        private UUID playerUuid;
        private String playerName;
        private String message;
        private String chatType;
        private String serverName;
        private String worldName;
        private java.sql.Timestamp timestamp;

        public UUID getPlayerUuid() {
            return playerUuid;
        }

        public void setPlayerUuid(UUID playerUuid) {
            this.playerUuid = playerUuid;
        }

        public String getPlayerName() {
            return playerName;
        }

        public void setPlayerName(String playerName) {
            this.playerName = playerName;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getChatType() {
            return chatType;
        }

        public void setChatType(String chatType) {
            this.chatType = chatType;
        }

        public String getServerName() {
            return serverName;
        }

        public void setServerName(String serverName) {
            this.serverName = serverName;
        }

        public String getWorldName() {
            return worldName;
        }

        public void setWorldName(String worldName) {
            this.worldName = worldName;
        }

        public java.sql.Timestamp getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(java.sql.Timestamp timestamp) {
            this.timestamp = timestamp;
        }
    }
}