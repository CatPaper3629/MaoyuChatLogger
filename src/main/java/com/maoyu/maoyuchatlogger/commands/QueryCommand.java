package com.maoyu.maoyuchatlogger.commands;

import com.maoyu.maoyuchatlogger.MaoyuChatLogger;
import com.maoyu.maoyuchatlogger.database.DatabaseManager;
import com.maoyu.maoyuchatlogger.utils.MessageUtils;
import org.bukkit.command.CommandSender;

import java.text.SimpleDateFormat;
import java.util.List;

public class QueryCommand {

    private final MaoyuChatLogger plugin;
    private final MessageUtils messageUtils;

    public QueryCommand(MaoyuChatLogger plugin) {
        this.plugin = plugin;
        this.messageUtils = new MessageUtils(plugin);
    }

    public void execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("maoyuchatlogger.query")) {
            sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("prefix") + messageUtils.getMessage("no-permission")));
            return;
        }

        if (args.length < 2) {
            sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("prefix") + "用法: /maoyu query <玩家> [数量]"));
            return;
        }

        String playerName = args[1];
        int limit = plugin.getConfigManager().getQueryMaxResults();

        if (args.length >= 3) {
            try {
                limit = Integer.parseInt(args[2]);
                if (limit < 1 || limit > 1000) {
                    sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("prefix") + "数量必须在 1-1000 之间！"));
                    return;
                }
            } catch (NumberFormatException e) {
                sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("prefix") + "无效的数量！"));
                return;
            }
        }

        List<DatabaseManager.ChatLog> logs = plugin.getDatabaseManager().queryChatLogs(playerName, limit);

        if (logs.isEmpty()) {
            sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("prefix") + messageUtils.getMessage("invalid-player", playerName)));
            return;
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat(plugin.getConfigManager().getTimeFormat());

        sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("query-header", playerName)));
        for (DatabaseManager.ChatLog log : logs) {
            String time = dateFormat.format(log.getTimestamp());
            sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("query-format", time, log.getPlayerName(), log.getMessage())));
        }
        sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("query-footer")));
    }
}