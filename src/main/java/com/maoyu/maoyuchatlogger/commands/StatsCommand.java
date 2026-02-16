package com.maoyu.maoyuchatlogger.commands;

import com.maoyu.maoyuchatlogger.MaoyuChatLogger;
import com.maoyu.maoyuchatlogger.utils.MessageUtils;
import org.bukkit.command.CommandSender;

public class StatsCommand {

    private final MaoyuChatLogger plugin;
    private final MessageUtils messageUtils;

    public StatsCommand(MaoyuChatLogger plugin) {
        this.plugin = plugin;
        this.messageUtils = new MessageUtils(plugin);
    }

    public void execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("maoyuchatlogger.stats")) {
            sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("prefix") + messageUtils.getMessage("no-permission")));
            return;
        }

        long totalLogs = plugin.getDatabaseManager().getTotalLogCount();
        long playerCount = plugin.getServer().getOnlinePlayers().size();

        sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("stats-header")));
        sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("stats-total", String.valueOf(totalLogs))));
        sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("stats-players", String.valueOf(playerCount))));
        sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("stats-footer")));
    }
}