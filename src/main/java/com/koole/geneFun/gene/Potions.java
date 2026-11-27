package com.koole.geneFun.gene;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.potion.PotionEffectType;

import java.util.Locale;

/** 只在服务器运行时解析药水；数据层只用字符串。 */
public final class Potions {

    private Potions() {
    }

    public static PotionEffectType resolve(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        return Registry.POTION_EFFECT_TYPE.get(NamespacedKey.minecraft(key.toLowerCase(Locale.ROOT)));
    }
}
