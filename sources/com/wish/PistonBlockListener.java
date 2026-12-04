package com.wish;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonExtendEvent;

/* loaded from: RedstoneGuard-1.0.1.jar:com/wish/PistonBlockListener.class */
public class PistonBlockListener implements Listener {
    private int maxPistonPush;
    private RedstoneBlocker redstoneBlocker;

    public PistonBlockListener(RedstoneGuard redstoneGuard, RedstoneBlocker redstoneBlocker) {
        this.maxPistonPush = redstoneGuard.getConfig().getInt("max_piston_push");
        this.redstoneBlocker = redstoneBlocker;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if (event.getBlocks().size() > this.maxPistonPush) {
            this.redstoneBlocker.block(event.getBlock());
            event.setCancelled(true);
        }
    }
}
