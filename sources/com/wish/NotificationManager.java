package com.wish;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

/* loaded from: RedstoneGuard-1.0.1.jar:com/wish/NotificationManager.class */
public class NotificationManager {
    private final RedstoneGuard plugin;
    private final Map<String, Long> lastNotification = new HashMap();
    private final Map<String, Integer> blockCounter = new HashMap();
    private final boolean enabled;
    private final String permission;
    private final int threshold;
    private final int cooldown;
    private final String alertMessage;

    public NotificationManager(RedstoneGuard plugin) {
        this.plugin = plugin;
        FileConfiguration config = plugin.getConfig();
        this.enabled = config.getBoolean("notifications.staff.enabled", true);
        this.permission = config.getString("notifications.staff.permission", "redstoneguard.notifications");
        this.threshold = config.getInt("notifications.staff.threshold", 50);
        this.cooldown = config.getInt("notifications.staff.cooldown", 60);
        this.alertMessage = config.getString("notifications.staff.messages.alert");
    }

    private String getChunkKey(Location location) {
        return location.getWorld().getName() + ":" + (location.getBlockX() >> 4) + ":" + (location.getBlockZ() >> 4);
    }

    public void handleBlock(Location location, Player player) {
        if (this.enabled) {
            String chunkKey = getChunkKey(location);
            long currentTime = System.currentTimeMillis();
            this.blockCounter.merge(chunkKey, 1, (v0, v1) -> {
                return Integer.sum(v0, v1);
            });
            if (this.blockCounter.get(chunkKey).intValue() >= this.threshold) {
                Long lastNotif = this.lastNotification.get(chunkKey);
                if (lastNotif == null || currentTime - lastNotif.longValue() >= this.cooldown * 1000) {
                    notifyStaff(location, player, this.blockCounter.get(chunkKey).intValue());
                    this.lastNotification.put(chunkKey, Long.valueOf(currentTime));
                    this.blockCounter.put(chunkKey, 0);
                }
            }
        }
    }

    private void notifyStaff(Location loc, Player player, int blocks) {
        String str = this.alertMessage;
        Holder[] holderArr = new Holder[7];
        holderArr[0] = new Holder("%x%", loc.getBlockX());
        holderArr[1] = new Holder("%y%", loc.getBlockY());
        holderArr[2] = new Holder("%z%", loc.getBlockZ());
        holderArr[3] = new Holder("%world%", loc.getWorld().getName());
        holderArr[4] = new Holder("%player%", player != null ? player.getName() : "Desconocido");
        holderArr[5] = new Holder("%blocks%", blocks);
        holderArr[6] = new Holder("%time%", this.cooldown);
        String message = Holders.replace(str, holderArr);
        Bukkit.getOnlinePlayers().stream().filter(p -> {
            return p.hasPermission(this.permission);
        }).forEach(p2 -> {
            p2.sendMessage(message);
        });
    }

    public void cleanup() {
        this.blockCounter.clear();
        this.lastNotification.clear();
    }
}
