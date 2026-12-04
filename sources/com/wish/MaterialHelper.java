package com.wish;

import org.bukkit.Material;

/* loaded from: RedstoneGuard-1.0.1.jar:com/wish/MaterialHelper.class */
public class MaterialHelper {
    public static Material REDSTONE_WIRE = getMaterial("REDSTONE_WIRE", "REDSTONE");
    public static Material REDSTONE_TORCH = getMaterial("REDSTONE_TORCH", "REDSTONE_TORCH_ON", "REDSTONE_TORCH");
    public static Material REDSTONE_BLOCK = getMaterial("REDSTONE_BLOCK");
    public static Material REPEATER = getMaterial("REPEATER", "DIODE", "DIODE_BLOCK_OFF");
    public static Material COMPARATOR = getMaterial("COMPARATOR", "REDSTONE_COMPARATOR", "REDSTONE_COMPARATOR_OFF");
    public static Material DISPENSER = getMaterial("DISPENSER");
    public static Material DROPPER = getMaterial("DROPPER");

    private static Material getMaterial(String... names) {
        for (String name : names) {
            try {
                return Material.valueOf(name);
            } catch (IllegalArgumentException e) {
            }
        }
        return Material.valueOf(names[0]);
    }

    public static boolean isRedstoneComponent(Material material) {
        return material == REDSTONE_WIRE || material == REDSTONE_TORCH || material == REDSTONE_BLOCK || material == REPEATER || material == COMPARATOR || material == DISPENSER || material == DROPPER;
    }
}
