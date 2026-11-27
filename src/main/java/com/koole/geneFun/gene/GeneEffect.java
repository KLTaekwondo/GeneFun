package com.koole.geneFun.gene;

/**
 * 一条效果：什么时候触发、触发什么、多强。
 *
 * <p>药水用**字符串 key**（如 {@code poison}）而不是 {@code PotionEffectType}，
 * 原因有两个：
 * <ul>
 *   <li>数据层不依赖 Bukkit 注册表，可以脱离服务器做测试</li>
 *   <li>以后把基因搬到 YAML 时，直接写字符串就行</li>
 * </ul>
 */
public record GeneEffect(Trigger trigger, String potionKey, int durationTicks, int amplifier) {

    public enum Trigger {
        /** 被吃掉时 */
        ON_EAT,
        /** 持续光环（暂未实现） */
        AURA
    }
}
