package com.koole.geneFun.crop;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.scheduler.BukkitRunnable;

/** 插件接管生长：每 2 秒推进一个阶段。 */
public final class GrowthTask extends BukkitRunnable {

    private static final int STAGE_INTERVAL_TICKS = 40;

    private final CropStore store;

    public GrowthTask(CropStore store) {
        this.store = store;
    }

    @Override
    public void run() {
        for (CropStore.Pos pos : store.positions()) {
            World world = Bukkit.getWorld(pos.world());
            if (world == null || !world.isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
                continue;
            }
            Block block = world.getBlockAt(pos.x(), pos.y(), pos.z());
            if (block.getType() != Material.CARROT) {
                continue;
            }
            if (!(block.getBlockData() instanceof Ageable ageable)) {
                continue;
            }
            if (ageable.getAge() >= ageable.getMaximumAge()) {
                continue;
            }
            ageable.setAge(ageable.getAge() + 1);
            block.setBlockData(ageable);
        }
    }

    public static long intervalTicks() {
        return STAGE_INTERVAL_TICKS;
    }
}
