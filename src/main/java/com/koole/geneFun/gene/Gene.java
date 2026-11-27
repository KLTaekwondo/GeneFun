package com.koole.geneFun.gene;

import java.util.List;

/**
 * 一个基因：一个名字，一组效果。
 *
 * @param id      唯一标识（序列化用，不要改）
 * @param label   显示名
 * @param effects 它带来的效果
 */
public record Gene(String id, String label, List<GeneEffect> effects) {

    public boolean hasEffect(GeneEffect.Trigger trigger) {
        return effects.stream().anyMatch(e -> e.trigger() == trigger);
    }
}
