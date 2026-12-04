package com.wish;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

/* loaded from: RedstoneGuard-1.0.1.jar:com/wish/RedstoneGuardCommand.class */
public class RedstoneGuardCommand implements CommandExecutor {
    private RedstoneGuard redstoneGuard;
    private RedstoneBlocker redstoneBlocker;

    public RedstoneGuardCommand(RedstoneGuard redstoneGuard, RedstoneBlocker redstoneBlocker) {
        this.redstoneGuard = redstoneGuard;
        this.redstoneBlocker = redstoneBlocker;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        FileConfiguration config = this.redstoneGuard.getConfig();
        if (args.length <= 0) {
            if (sender.hasPermission("redstoneguard.stats")) {
                sender.sendMessage(Holders.replace(config.getString("messages.statistics"), new Holder("%total_redstone%", this.redstoneBlocker.getTotalRedstoneActivated()), new Holder("%blocked_redstone%", this.redstoneBlocker.getTotalRedstoneBlocked()), new Holder("%current_period%", this.redstoneBlocker.getPeriod()), new Holder("%block_period%", config.getString("block_period")), new Holder("%block_threshold%", config.getString("blocks.threshold.GLOBAL")), new Holder("%cache_stats%", this.redstoneBlocker.getCacheStats())));
                return true;
            }
            sender.sendMessage(Holders.replace(config.getString("messages.no_permission"), new Holder[0]));
            return true;
        } else if (args[0].equals("reload")) {
            if (sender.hasPermission("redstoneguard.reload")) {
                this.redstoneGuard.reload();
                sender.sendMessage(Holders.replace(config.getString("messages.reload"), new Holder[0]));
                return true;
            }
            sender.sendMessage(Holders.replace(config.getString("messages.no_permission"), new Holder[0]));
            return true;
        } else {
            sender.sendMessage(Holders.replace(config.getString("messages.argument_not_found"), new Holder("%argument%", args[0])));
            return true;
        }
    }
}
