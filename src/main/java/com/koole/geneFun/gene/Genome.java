package com.koole.geneFun.gene;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * 基因组：3 个位点 × 2 个等位，共 6 个基因。
 *
 * <p>序列化格式：{@code [版本号, 基因0, 基因1, ..., 基因5]}。
 * 版本号是为了以后结构变了还能识别老数据。
 */
public final class Genome {

    public static final int VERSION = 1;
    public static final int LOCI = 3;

    private final int[] genes;

    public Genome(int[] genes) {
        if (genes.length != LOCI * 2) {
            throw new IllegalArgumentException("基因组长度必须是 " + (LOCI * 2));
        }
        for (int index : genes) {
            if (index < 0 || index >= GeneRegistry.size()) {
                throw new IllegalArgumentException("未知基因索引：" + index);
            }
        }
        this.genes = genes.clone();
    }

    public static Genome random(Random random) {
        int[] genes = new int[LOCI * 2];
        for (int i = 0; i < genes.length; i++) {
            genes[i] = random.nextInt(GeneRegistry.size());
        }
        return new Genome(genes);
    }

    public byte[] serialize() {
        byte[] out = new byte[1 + genes.length];
        out[0] = (byte) VERSION;
        for (int i = 0; i < genes.length; i++) {
            out[i + 1] = (byte) genes[i];
        }
        return out;
    }

    /** 反序列化；版本不对或数据损坏时返回 null */
    public static Genome deserialize(byte[] data) {
        if (data == null || data.length != 1 + LOCI * 2 || data[0] != VERSION) {
            return null;
        }
        int[] genes = new int[LOCI * 2];
        for (int i = 0; i < genes.length; i++) {
            genes[i] = data[i + 1] & 0xFF;
        }
        try {
            return new Genome(genes);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public int at(int index) {
        return genes[index];
    }

    public int[] raw() {
        return genes.clone();
    }

    public List<Gene> allGenes() {
        List<Gene> list = new ArrayList<>(genes.length);
        for (int index : genes) {
            list.add(GeneRegistry.get(index));
        }
        return list;
    }

    /** 去重后的基因（用于展示和套用效果） */
    public List<Gene> uniqueGenes() {
        Set<String> seen = new LinkedHashSet<>();
        List<Gene> list = new ArrayList<>();
        for (Gene gene : allGenes()) {
            if (seen.add(gene.id())) {
                list.add(gene);
            }
        }
        return list;
    }

    public boolean has(String geneId) {
        return uniqueGenes().stream().anyMatch(g -> g.id().equals(geneId));
    }

    /** 玩家可读：剧毒 ×2 / 常态 ×4 */
    public String describe() {
        StringBuilder sb = new StringBuilder();
        for (Gene gene : uniqueGenes()) {
            long count = allGenes().stream().filter(g -> g.id().equals(gene.id())).count();
            if (!sb.isEmpty()) {
                sb.append(" / ");
            }
            sb.append(gene.label()).append(" ×").append(count);
        }
        return sb.toString();
    }
}
