package com.maoyu.maoyuchatlogger.commands;

import com.maoyu.maoyuchatlogger.MaoyuChatLogger;
import com.maoyu.maoyuchatlogger.utils.MessageUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CommandManager implements CommandExecutor, TabCompleter {

    private final MaoyuChatLogger plugin;
    private final MessageUtils messageUtils;

    public CommandManager(MaoyuChatLogger plugin) {
        this.plugin = plugin;
        this.messageUtils = new MessageUtils(plugin);
        plugin.getCommand("maoyu").setExecutor(this);
        plugin.getCommand("maoyu").setTabCompleter(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "help":
                new HelpCommand(plugin).execute(sender, args);
                break;
            case "reload":
                new ReloadCommand(plugin).execute(sender, args);
                break;
            case "query":
                new QueryCommand(plugin).execute(sender, args);
                break;
            case "stats":
                new StatsCommand(plugin).execute(sender, args);
                break;
            default:
                sender.sendMessage(messageUtils.getMessage("prefix") + messageUtils.getMessage("command-error", "未知命令"));
                sendHelp(sender);
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("help");
            completions.add("reload");
            completions.add("query");
            completions.add("stats");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("query")) {
            for (org.bukkit.entity.Player player : plugin.getServer().getOnlinePlayers()) {
                completions.add(player.getName());
            }
        }

        return completions.stream()
                .filter(s -> s.toLowerCase().startsWith(args[args.length - 1].toLowerCase()))
                .collect(Collectors.toList());
    }

    private void sendHelp(CommandSender sender) {
        new HelpCommand(plugin).execute(sender, new String[0]);
    }
}