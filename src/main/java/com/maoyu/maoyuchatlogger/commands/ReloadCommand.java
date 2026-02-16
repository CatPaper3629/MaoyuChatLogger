package com.maoyu.maoyuchatlogger.commands;

import com.maoyu.maoyuchatlogger.MaoyuChatLogger;
import com.maoyu.maoyuchatlogger.utils.MessageUtils;
import org.bukkit.command.CommandSender;

public class ReloadCommand {

    private final MaoyuChatLogger plugin;
    private final MessageUtils messageUtils;

    public ReloadCommand(MaoyuChatLogger plugin) {
        this.plugin = plugin;
        this.messageUtils = new MessageUtils(plugin);
    }

    public void execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("maoyuchatlogger.reload")) {
            sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("prefix") + messageUtils.getMessage("no-permission")));
            return;
        }

        try {
            plugin.reload();
            sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("prefix") + messageUtils.getMessage("reload-success")));
        } catch (Exception e) {
            sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("prefix") + messageUtils.getMessage("reload-failed", e.getMessage())));
        }
    }
}