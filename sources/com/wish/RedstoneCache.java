package com.wish;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.configuration.Configuration;
import org.bukkit.entity.Player;

/* loaded from: RedstoneGuard-1.0.1.jar:com/wish/RedstoneCache.class */
public class RedstoneCache {
    private final Map<String, Boolean> bypassCache;
    private final Map<String, Long> lastCheckTime;
    private final long cacheExpiry;
    private long lastCleanup;
    private final long cleanupInterval;
    private final boolean useConcurrentMaps;
    private final int initialSize;

    public RedstoneCache(Configuration config) {
        this.cacheExpiry = config.getLong("cache.expiry", 30000L);
        this.cleanupInterval = config.getLong("cache.cleanup_interval", 300000L);
        this.useConcurrentMaps = config.getBoolean("cache.use_concurrent_maps", true);
        this.initialSize = config.getInt("cache.initial_size", 1000);
        if (this.useConcurrentMaps) {
            this.bypassCache = new ConcurrentHashMap(this.initialSize);
            this.lastCheckTime = new ConcurrentHashMap(this.initialSize);
        } else {
            this.bypassCache = new HashMap(this.initialSize);
            this.lastCheckTime = new HashMap(this.initialSize);
        }
        this.lastCleanup = System.currentTimeMillis();
    }

    private void cleanupOldData() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - this.lastCleanup < this.cleanupInterval) {
            return;
        }
        Iterator<Map.Entry<String, Long>> iterator = this.lastCheckTime.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Long> entry = iterator.next();
            if (currentTime - entry.getValue().longValue() > this.cacheExpiry) {
                String uuid = entry.getKey();
                iterator.remove();
                this.bypassCache.remove(uuid);
            }
        }
        this.lastCleanup = currentTime;
    }

    public void cacheBypassPermission(Player player, boolean hasPermission) {
        if (player == null) {
            return;
        }
        cleanupOldData();
        String uuid = player.getUniqueId().toString();
        this.bypassCache.put(uuid, Boolean.valueOf(hasPermission));
        this.lastCheckTime.put(uuid, Long.valueOf(System.currentTimeMillis()));
    }

    public Boolean getBypassPermission(Player player) {
        if (player == null) {
            return null;
        }
        cleanupOldData();
        String uuid = player.getUniqueId().toString();
        Long lastCheck = this.lastCheckTime.get(uuid);
        if (lastCheck == null) {
            return null;
        }
        if (System.currentTimeMillis() - lastCheck.longValue() > this.cacheExpiry) {
            this.bypassCache.remove(uuid);
            this.lastCheckTime.remove(uuid);
            return null;
        }
        return this.bypassCache.get(uuid);
    }

    public void clearCache() {
        this.bypassCache.clear();
        this.lastCheckTime.clear();
        this.lastCleanup = System.currentTimeMillis();
    }

    public String getStats() {
        Object[] objArr = new Object[3];
        objArr[0] = Integer.valueOf(this.bypassCache.size());
        objArr[1] = Long.valueOf(System.currentTimeMillis() - this.lastCleanup);
        objArr[2] = this.useConcurrentMaps ? "Concurrent" : "Standard";
        return String.format("Cache size: %d, Last cleanup: %d ms ago, Type: %s", objArr);
    }
}
