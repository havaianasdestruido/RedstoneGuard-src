package com.wish;

import org.bukkit.Chunk;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockRedstoneEvent;

/* loaded from: RedstoneGuard-1.0.1.jar:com/wish/RedstoneListener.class */
public class RedstoneListener implements Listener {
    private RedstoneBlocker redstoneBlocker;

    public RedstoneListener(RedstoneBlocker redstoneBlocker) {
        this.redstoneBlocker = redstoneBlocker;
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();
        if (MaterialHelper.isRedstoneComponent(block.getType())) {
            this.redstoneBlocker.setLastInteractedPlayer(event.getPlayer());
        }
    }

    @EventHandler
    public void onRedstone(BlockRedstoneEvent event) {
        int oldCurrent = event.getOldCurrent();
        int newCurrent = event.getNewCurrent();
        if (oldCurrent == 0 && newCurrent > 0) {
            Block block = event.getBlock();
            Chunk chunk = block.getChunk();
            if (this.redstoneBlocker.reachedThreshold(chunk, block)) {
                event.setNewCurrent(0);
                this.redstoneBlocker.block(block);
                return;
            }
            this.redstoneBlocker.activate(chunk, block);
        }
    }
}
