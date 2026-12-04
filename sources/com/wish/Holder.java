package com.wish;

import java.text.DecimalFormat;
import org.bukkit.ChatColor;

/* loaded from: RedstoneGuard-1.0.1.jar:com/wish/Holder.class */
public class Holder {
    private String key;
    private String value;

    public static String replace(String text, Holder... holders) {
        String text2 = ChatColor.translateAlternateColorCodes('&', text);
        for (Holder holder : holders) {
            String value = holder.getValue();
            text2 = text2.replace(holder.getKey(), value != null ? value : "");
        }
        return text2;
    }

    public Holder(String key, String value) {
        this.key = key;
        this.value = value;
    }

    public Holder(String key, int value) {
        this(key, new DecimalFormat("###,###,###,###").format(value));
    }

    public Holder(String key, long value) {
        this(key, new DecimalFormat("###,###,###,###").format(value));
    }

    public String getKey() {
        return this.key;
    }

    public String getValue() {
        return this.value;
    }
}
