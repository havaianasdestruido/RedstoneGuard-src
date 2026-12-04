package com.wish;

import org.bukkit.ChatColor;

/* loaded from: RedstoneGuard-1.0.1.jar:com/wish/Holders.class */
public class Holders {
    public static String replace(String text, Holder... holders) {
        String text2 = ChatColor.translateAlternateColorCodes('&', text);
        for (Holder holder : holders) {
            text2 = text2.replace(holder.getKey(), holder.getValue());
        }
        return text2;
    }
}
