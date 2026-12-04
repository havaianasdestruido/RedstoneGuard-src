package com.wish;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.Chunk;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

/* loaded from: RedstoneGuard-1.0.1.jar:com/wish/RedstoneBlocker.class */
public class RedstoneBlocker {
    private Map<String, Integer> activations = new HashMap();
    private long lastPeriod = 0;
    private int totalRedstoneActivated = 0;
    private int totalRedstoneBlocked = 0;
    private Map<Material, Integer> thresholds = new HashMap();
    private String effectName;
    private int effectData;
    private int blockPeriod;
    private int globalThreshold;
    private int chunkBlockThreshold;
    private Player lastInteractedPlayer;
    private final RedstoneCache cache;
    private final NotificationManager notificationManager;
    private final String blockIdFormat;
    private final String chunkIdFormat;
    private final double effectOffsetX;
    private final double effectOffsetY;
    private final double effectOffsetZ;

    public String getCacheStats() {
        return this.cache.getStats();
    }

    /* JADX WARN: Removed duplicated region for block: B:31:0x01f0 A[Catch: IllegalArgumentException -> 0x0283, TryCatch #0 {IllegalArgumentException -> 0x0283, blocks: (B:6:0x0107, B:7:0x0113, B:8:0x0154, B:11:0x0164, B:14:0x0174, B:17:0x0184, B:20:0x0194, B:23:0x01a4, B:26:0x01b4, B:30:0x01c4, B:31:0x01f0, B:32:0x0205, B:33:0x021a, B:34:0x022f, B:35:0x0244, B:36:0x0259, B:37:0x026e), top: B:42:0x0107 }] */
    /* JADX WARN: Removed duplicated region for block: B:32:0x0205 A[Catch: IllegalArgumentException -> 0x0283, TryCatch #0 {IllegalArgumentException -> 0x0283, blocks: (B:6:0x0107, B:7:0x0113, B:8:0x0154, B:11:0x0164, B:14:0x0174, B:17:0x0184, B:20:0x0194, B:23:0x01a4, B:26:0x01b4, B:30:0x01c4, B:31:0x01f0, B:32:0x0205, B:33:0x021a, B:34:0x022f, B:35:0x0244, B:36:0x0259, B:37:0x026e), top: B:42:0x0107 }] */
    /* JADX WARN: Removed duplicated region for block: B:33:0x021a A[Catch: IllegalArgumentException -> 0x0283, TryCatch #0 {IllegalArgumentException -> 0x0283, blocks: (B:6:0x0107, B:7:0x0113, B:8:0x0154, B:11:0x0164, B:14:0x0174, B:17:0x0184, B:20:0x0194, B:23:0x01a4, B:26:0x01b4, B:30:0x01c4, B:31:0x01f0, B:32:0x0205, B:33:0x021a, B:34:0x022f, B:35:0x0244, B:36:0x0259, B:37:0x026e), top: B:42:0x0107 }] */
    /* JADX WARN: Removed duplicated region for block: B:34:0x022f A[Catch: IllegalArgumentException -> 0x0283, TryCatch #0 {IllegalArgumentException -> 0x0283, blocks: (B:6:0x0107, B:7:0x0113, B:8:0x0154, B:11:0x0164, B:14:0x0174, B:17:0x0184, B:20:0x0194, B:23:0x01a4, B:26:0x01b4, B:30:0x01c4, B:31:0x01f0, B:32:0x0205, B:33:0x021a, B:34:0x022f, B:35:0x0244, B:36:0x0259, B:37:0x026e), top: B:42:0x0107 }] */
    /* JADX WARN: Removed duplicated region for block: B:35:0x0244 A[Catch: IllegalArgumentException -> 0x0283, TryCatch #0 {IllegalArgumentException -> 0x0283, blocks: (B:6:0x0107, B:7:0x0113, B:8:0x0154, B:11:0x0164, B:14:0x0174, B:17:0x0184, B:20:0x0194, B:23:0x01a4, B:26:0x01b4, B:30:0x01c4, B:31:0x01f0, B:32:0x0205, B:33:0x021a, B:34:0x022f, B:35:0x0244, B:36:0x0259, B:37:0x026e), top: B:42:0x0107 }] */
    /* JADX WARN: Removed duplicated region for block: B:36:0x0259 A[Catch: IllegalArgumentException -> 0x0283, TryCatch #0 {IllegalArgumentException -> 0x0283, blocks: (B:6:0x0107, B:7:0x0113, B:8:0x0154, B:11:0x0164, B:14:0x0174, B:17:0x0184, B:20:0x0194, B:23:0x01a4, B:26:0x01b4, B:30:0x01c4, B:31:0x01f0, B:32:0x0205, B:33:0x021a, B:34:0x022f, B:35:0x0244, B:36:0x0259, B:37:0x026e), top: B:42:0x0107 }] */
    /* JADX WARN: Removed duplicated region for block: B:37:0x026e A[Catch: IllegalArgumentException -> 0x0283, TryCatch #0 {IllegalArgumentException -> 0x0283, blocks: (B:6:0x0107, B:7:0x0113, B:8:0x0154, B:11:0x0164, B:14:0x0174, B:17:0x0184, B:20:0x0194, B:23:0x01a4, B:26:0x01b4, B:30:0x01c4, B:31:0x01f0, B:32:0x0205, B:33:0x021a, B:34:0x022f, B:35:0x0244, B:36:0x0259, B:37:0x026e), top: B:42:0x0107 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public RedstoneBlocker(com.wish.RedstoneGuard r7) {
        /*
            Method dump skipped, instructions count: 649
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.wish.RedstoneBlocker.<init>(com.wish.RedstoneGuard):void");
    }

    private int getThreshold(Material type) {
        return this.thresholds.getOrDefault(type, Integer.valueOf(this.globalThreshold)).intValue();
    }

    public int getActivations(Block block) {
        return this.activations.getOrDefault(toXYZId(block), 0).intValue();
    }

    public int getActivations(Chunk chunk) {
        return this.activations.getOrDefault(toXYZId(chunk), 0).intValue();
    }

    private void updatePeriod(long currentMillis) {
        long timeSinceLastPeriod = currentMillis - this.lastPeriod;
        if (timeSinceLastPeriod >= this.blockPeriod) {
            this.lastPeriod = currentMillis;
        }
    }

    public long getPeriod() {
        long currentMillis = System.currentTimeMillis();
        updatePeriod(currentMillis);
        return currentMillis - this.lastPeriod;
    }

    private void updateActivations() {
        if (getPeriod() == 0) {
            this.activations.clear();
        }
    }

    public void activate(Chunk chunk, Block block) {
        updateActivations();
        this.activations.put(toXYZId(block), Integer.valueOf(getActivations(block) + 1));
        this.activations.put(toXYZId(chunk), Integer.valueOf(getActivations(chunk) + 1));
        this.totalRedstoneActivated++;
    }

    private String toXYZId(Block block) {
        return this.blockIdFormat.replace("%x%", String.valueOf(block.getX())).replace("%y%", String.valueOf(block.getY())).replace("%z%", String.valueOf(block.getZ()));
    }

    private String toXYZId(Chunk chunk) {
        return this.chunkIdFormat.replace("%x%", String.valueOf(chunk.getX())).replace("%z%", String.valueOf(chunk.getZ()));
    }

    private void playEffect(Block block, String effectName, int effectData) {
        if (effectName != null && !effectName.isEmpty()) {
            try {
                Effect effect = Effect.valueOf(effectName.toUpperCase());
                block.getWorld().playEffect(block.getLocation().add(this.effectOffsetX, this.effectOffsetY, this.effectOffsetZ), effect, effectData);
            } catch (IllegalArgumentException e) {
                block.getWorld().playEffect(block.getLocation().add(this.effectOffsetX, this.effectOffsetY, this.effectOffsetZ), Effect.SMOKE, 0);
            }
        }
    }

    private void playBlockEffect(Block block) {
        playEffect(block, this.effectName, this.effectData);
    }

    public void block(Block block) {
        updateActivations();
        this.totalRedstoneBlocked++;
        playBlockEffect(block);
        this.notificationManager.handleBlock(block.getLocation(), this.lastInteractedPlayer);
    }

    public int getTotalRedstoneActivated() {
        return this.totalRedstoneActivated;
    }

    public int getTotalRedstoneBlocked() {
        return this.totalRedstoneBlocked;
    }

    public void setLastInteractedPlayer(Player player) {
        this.lastInteractedPlayer = player;
    }

    public Player getLastInteractedPlayer() {
        return this.lastInteractedPlayer;
    }

    public boolean reachedThreshold(Chunk chunk, Block block) {
        if (this.lastInteractedPlayer != null) {
            Boolean cachedPermission = this.cache.getBypassPermission(this.lastInteractedPlayer);
            if (cachedPermission == null) {
                boolean hasPermission = this.lastInteractedPlayer.hasPermission("redstoneguard.bypass");
                this.cache.cacheBypassPermission(this.lastInteractedPlayer, hasPermission);
                if (hasPermission) {
                    return false;
                }
            } else if (cachedPermission.booleanValue()) {
                return false;
            }
        }
        if (this.chunkBlockThreshold > -1 && getActivations(chunk) > this.chunkBlockThreshold) {
            return true;
        }
        int blockThreshold = getThreshold(block.getType());
        if (blockThreshold == -1) {
            return false;
        }
        updateActivations();
        return getActivations(block) > blockThreshold;
    }

    public void clearCache() {
        this.cache.clearCache();
        this.activations.clear();
        this.lastPeriod = 0L;
        this.totalRedstoneActivated = 0;
        this.totalRedstoneBlocked = 0;
    }
}
