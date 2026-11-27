package com.koole.geneFun.gene;

import java.util.ArrayList;
import java.util.List;

/**
 * 基因库。
 *
 * <p>现在是硬编码，验证完玩法后应该搬到 YAML，让服主自己加基因。
 */
public final class GeneRegistry {

    private static final List<Gene> ALL = new ArrayList<>();

    static {
        add(new Gene("normal", "常态", List.of()));
        add(new Gene("toxic", "剧毒", List.of(
                new GeneEffect(GeneEffect.Trigger.ON_EAT, "poison", 300, 0))));
        add(new Gene("toxic_strong", "烈毒", List.of(
                new GeneEffect(GeneEffect.Trigger.ON_EAT, "poison", 600, 1))));
        add(new Gene("nausea", "致幻", List.of(
                new GeneEffect(GeneEffect.Trigger.ON_EAT, "nausea", 200, 0))));
    }

    private GeneRegistry() {
    }

    private static void add(Gene gene) {
        ALL.add(gene);
    }

    public static Gene get(int index) {
        return ALL.get(index);
    }

    public static int size() {
        return ALL.size();
    }

    public static int indexOf(String id) {
        for (int i = 0; i < ALL.size(); i++) {
            if (ALL.get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    public static List<Gene> all() {
        return List.copyOf(ALL);
    }
}
