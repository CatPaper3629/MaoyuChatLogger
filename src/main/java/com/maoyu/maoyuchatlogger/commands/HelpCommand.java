package com.maoyu.maoyuchatlogger.commands;

import com.maoyu.maoyuchatlogger.MaoyuChatLogger;
import com.maoyu.maoyuchatlogger.utils.MessageUtils;
import org.bukkit.command.CommandSender;

public class HelpCommand {

    private final MaoyuChatLogger plugin;
    private final MessageUtils messageUtils;

    public HelpCommand(MaoyuChatLogger plugin) {
        this.plugin = plugin;
        this.messageUtils = new MessageUtils(plugin);
    }

    public void execute(CommandSender sender, String[] args) {
        sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("help-header")));
        sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("help-help")));
        sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("help-reload")));
        sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("help-query")));
        sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("help-stats")));
        sender.sendMessage(messageUtils.colorize(messageUtils.getMessage("help-footer")));
    }
}