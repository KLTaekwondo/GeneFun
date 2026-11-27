package com.koole.geneFun.crop;

import com.koole.geneFun.gene.Gene;
import com.koole.geneFun.gene.GeneEffect;
import com.koole.geneFun.gene.Genome;
import com.koole.geneFun.gene.Potions;
import com.koole.geneFun.item.GeneItems;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Ageable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;

import java.util.Random;

/**
 * 作物的完整生命周期：
 * 种下 → 写数据 → 接管生长 → 收获 → 掉落带基因的产物 → 吃掉触发效果。
 */
public final class CropListener implements Listener {

    private final Plugin plugin;
    private final CropStore store;
    private final Random random = new Random();

    public CropListener(Plugin plugin, CropStore store) {
        this.plugin = plugin;
        this.store = store;
    }

    // ---- ① 种下：把物品上的基因写进方块 ----

    @EventHandler
    public void onPlant(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Block clicked = event.getClickedBlock();
        if (clicked == null || clicked.getType() != Material.FARMLAND) {
            return;
        }
        ItemStack item = event.getItem();
        Genome genome = GeneItems.read(plugin, item);
        if (genome == null) {
            return;
        }
        Block target = clicked.getRelative(BlockFace.UP);
        if (!target.getType().isAir()) {
            return;
        }

        target.setType(Material.CARROT, false);
        if (target.getBlockData() instanceof Ageable ageable) {
            ageable.setAge(0);
            target.setBlockData(ageable);
        }
        store.track(target, genome.serialize());

        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - 1);
        }
        event.setCancelled(true);
    }

    // ---- ② 生长：原版生长全部取消，由 GrowthTask 接管 ----

    @EventHandler(ignoreCancelled = true)
    public void onGrow(BlockGrowEvent event) {
        if (store.isTracked(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    // ---- ③ 收获：取消默认掉落，改掉带基因的产物 ----

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.CARROT) {
            return;
        }
        byte[] data = store.get(block);
        if (data == null) {
            return;
        }
        Genome genome = Genome.deserialize(data);
        event.setDropItems(false);

        if (genome != null) {
            boolean mature = block.getBlockData() instanceof Ageable ageable
                    && ageable.getAge() >= ageable.getMaximumAge();
            int amount = mature ? 1 + random.nextInt(3) : 1;
            for (int i = 0; i < amount; i++) {
                block.getWorld().dropItemNaturally(
                        block.getLocation().add(0.5, 0.2, 0.5),
                        GeneItems.carrot(plugin, genome));
            }
        }
        store.untrack(block);
    }

    // ---- 数据清理：爆炸 / 区块加载 ----

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent event) {
        for (Block block : event.blockList()) {
            if (block.getType() == Material.CARROT) {
                store.untrack(block);
            }
        }
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        for (Block block : event.blockList()) {
            if (block.getType() == Material.CARROT) {
                store.untrack(block);
            }
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        store.loadChunk(event.getChunk());
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        store.unloadChunk(event.getChunk());
    }

    // ---- ④ 吃掉：从基因现算效果 ----

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        Genome genome = GeneItems.read(plugin, event.getItem());
        if (genome == null) {
            return;
        }
        for (Gene gene : genome.uniqueGenes()) {
            for (GeneEffect effect : gene.effects()) {
                if (effect.trigger() != GeneEffect.Trigger.ON_EAT) {
                    continue;
                }
                var potion = Potions.resolve(effect.potionKey());
                if (potion != null) {
                    event.getPlayer().addPotionEffect(
                            new PotionEffect(potion, effect.durationTicks(), effect.amplifier()));
                }
            }
        }
    }
}
