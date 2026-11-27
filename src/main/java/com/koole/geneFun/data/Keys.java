package com.koole.geneFun.data;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

/** PDC 的 key 统一放这里，避免拼错。 */
public final class Keys {

    private Keys() {
    }

    /** 物品 / 方块上存基因的 key */
    public static NamespacedKey genome(Plugin plugin) {
        return new NamespacedKey(plugin, "genome");
    }
}
