package com.koole.geneFun.item;

import com.koole.geneFun.data.Keys;
import com.koole.geneFun.gene.Gene;
import com.koole.geneFun.gene.Genome;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

/** 带基因的胡萝卜：种下去的是它，吃下去的也是它。 */
public final class GeneItems {

    private GeneItems() {
    }

    public static ItemStack carrot(Plugin plugin, Genome genome) {
        ItemStack item = new ItemStack(Material.CARROT);
        ItemMeta meta = item.getItemMeta();

        boolean toxic = genome.uniqueGenes().stream().anyMatch(g -> !g.effects().isEmpty());
        meta.displayName(Component.text(
                toxic ? "变异胡萝卜" : "胡萝卜",
                toxic ? NamedTextColor.GREEN : NamedTextColor.WHITE));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("基因：" + genome.describe(), NamedTextColor.GRAY));
        for (Gene gene : genome.uniqueGenes()) {
            if (!gene.effects().isEmpty()) {
                lore.add(Component.text("· " + gene.label(), NamedTextColor.DARK_GREEN));
            }
        }
        meta.lore(lore);

        meta.getPersistentDataContainer().set(
                Keys.genome(plugin), PersistentDataType.BYTE_ARRAY, genome.serialize());
        item.setItemMeta(meta);
        return item;
    }

    /** 读取物品上的基因；没有则返回 null */
    public static Genome read(Plugin plugin, ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        byte[] data = item.getItemMeta().getPersistentDataContainer()
                .get(Keys.genome(plugin), PersistentDataType.BYTE_ARRAY);
        return data == null ? null : Genome.deserialize(data);
    }
}
