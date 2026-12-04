package com.wish;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.bukkit.Chunk;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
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

    /* Reconstructed by hand from the original bytecode in resources/com/wish/RedstoneBlocker.class
       (the decompiler failed on this method). See FIXLOG.md for the bytecode evidence. */
    public RedstoneBlocker(com.wish.RedstoneGuard redstoneGuard) {
        Configuration config = redstoneGuard.getConfig();
        this.globalThreshold = config.getInt("blocks.threshold.GLOBAL", 3);
        this.effectName = config.getString("block_effect");
        this.blockPeriod = config.getInt("block_period", 3000);
        this.effectData = config.getInt("block_effect_data");
        this.chunkBlockThreshold = config.getInt("chunks.threshold", 1024);
        this.blockIdFormat = config.getString("tracking.block_id_format", "%x%/%y%/%z%");
        this.chunkIdFormat = config.getString("tracking.chunk_id_format", "%x%/%z%");
        this.effectOffsetX = config.getDouble("effects.offset.x", 0.5D);
        this.effectOffsetY = config.getDouble("effects.offset.y", 0.0D);
        this.effectOffsetZ = config.getDouble("effects.offset.z", 0.5D);
        this.cache = new RedstoneCache(config);
        this.notificationManager = new NotificationManager(redstoneGuard);
        ConfigurationSection thresholdSection = config.getConfigurationSection("blocks.threshold");
        try {
            Iterator<String> iterator = thresholdSection.getKeys(false).iterator();
            while (iterator.hasNext()) {
                String key = (String) iterator.next();
                int value = thresholdSection.getInt(key);
                switch (key) {
                    case "REDSTONE_WIRE":
                        this.thresholds.put(MaterialHelper.REDSTONE_WIRE, Integer.valueOf(value));
                        break;
                    case "REDSTONE_TORCH":
                        this.thresholds.put(MaterialHelper.REDSTONE_TORCH, Integer.valueOf(value));
                        break;
                    case "REDSTONE_BLOCK":
                        this.thresholds.put(MaterialHelper.REDSTONE_BLOCK, Integer.valueOf(value));
                        break;
                    case "REPEATER":
                        this.thresholds.put(MaterialHelper.REPEATER, Integer.valueOf(value));
                        break;
                    case "COMPARATOR":
                        this.thresholds.put(MaterialHelper.COMPARATOR, Integer.valueOf(value));
                        break;
                    case "DISPENSER":
                        this.thresholds.put(MaterialHelper.DISPENSER, Integer.valueOf(value));
                        break;
                    case "DROPPER":
                        this.thresholds.put(MaterialHelper.DROPPER, Integer.valueOf(value));
                        break;
                    default:
                        break;
                }
            }
        } catch (IllegalArgumentException e) {
        }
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
