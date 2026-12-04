package com.wish;

import org.bukkit.ChatColor;
import org.bukkit.Server;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

/* loaded from: RedstoneGuard-1.0.1.jar:com/wish/RedstoneGuard.class */
public class RedstoneGuard extends JavaPlugin {
    private RedstoneBlocker redstoneBlocker;

    public void onEnable() {
        getServer().getConsoleSender().sendMessage(ChatColor.RED + "\n██████╗ ███████╗██████╗ ███████╗████████╗ ██████╗ ███╗   ██╗███████╗ ██████╗ ██╗   ██╗ █████╗ ██████╗ ██████╗ \n██╔══██╗██╔════╝██╔══██╗██╔════╝╚══██╔══╝██╔═══██╗████╗  ██║██╔════╝██╔════╝ ██║   ██║██╔══██╗██╔══██╗██╔══██╗\n██████╔╝█████╗  ██║  ██║███████╗   ██║   ██║   ██║██╔██╗ ██║█████╗  ██║  ███╗██║   ██║███████║██████╔╝██║  ██║\n██╔══██╗██╔══╝  ██║  ██║╚════██║   ██║   ██║   ██║██║╚██╗██║██╔══╝  ██║   ██║██║   ██║██╔══██║██╔══██╗██║  ██║\n██║  ██║███████╗██████╔╝███████║   ██║   ╚██████╔╝██║ ╚████║███████╗╚██████╔╝╚██████╔╝██║  ██║██║  ██║██████╔╝\n╚═╝  ╚═╝╚══════╝╚═════╝ ╚══════╝   ╚═╝    ╚═════╝ ╚═╝  ╚═══╝╚══════╝ ╚═════╝  ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝╚═════╝ \n" + ChatColor.YELLOW + "                                Version " + getDescription().getVersion() + "\n" + ChatColor.GRAY + "                                by " + ChatColor.WHITE + "wwishh " + ChatColor.RED + "❤\n");
        getLogger().info("Initializing RedstoneGuard...");
        reload();
        getLogger().info("RedstoneGuard has been successfully enabled! by wwishh");
    }

    public void onDisable() {
        getLogger().info("Disabling RedstoneGuard...");
        if (this.redstoneBlocker != null) {
            this.redstoneBlocker.clearCache();
        }
        HandlerList.unregisterAll(this);
        getLogger().info("RedstoneGuard has been successfully disabled! by wwishh");
    }

    public void registerRedstoneBlocker() {
        this.redstoneBlocker = new RedstoneBlocker(this);
    }

    public void registerCommands() {
        getCommand("redstoneguard").setExecutor(new RedstoneGuardCommand(this, this.redstoneBlocker));
    }

    public void registerListeners() {
        Server server = getServer();
        PluginManager pluginManager = server.getPluginManager();
        HandlerList.unregisterAll(this);
        pluginManager.registerEvents(new PistonBlockListener(this, this.redstoneBlocker), this);
        pluginManager.registerEvents(new RedstoneListener(this.redstoneBlocker), this);
    }

    public void reload() {
        saveDefaultConfig();
        reloadConfig();
        if (this.redstoneBlocker != null) {
            this.redstoneBlocker.clearCache();
        }
        registerRedstoneBlocker();
        registerCommands();
        registerListeners();
    }
}
