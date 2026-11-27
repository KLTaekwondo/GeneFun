package com.koole.geneFun.crop;

import org.bukkit.Chunk;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 作物数据仓库。
 *
 * <p>原版作物方块没有 TileEntity，没地方挂数据，所以只能挂在**区块 PDC** 上：
 * key 是 {@code g.x.y.z}，值是基因字节数组。
 *
 * <p>内存里维护一份索引，避免每次都去翻区块数据。
 */
public final class CropStore {

    public record Pos(UUID world, int x, int y, int z) {
    }

    private static final String PREFIX = "g.";

    private final Plugin plugin;
    private final Map<Pos, byte[]> data = new HashMap<>();

    public CropStore(Plugin plugin) {
        this.plugin = plugin;
    }

    public void track(Block block, byte[] genome) {
        Pos pos = pos(block);
        block.getChunk().getPersistentDataContainer()
                .set(key(pos), PersistentDataType.BYTE_ARRAY, genome);
        data.put(pos, genome);
    }

    public byte[] get(Block block) {
        return data.get(pos(block));
    }

    public boolean isTracked(Block block) {
        return data.containsKey(pos(block));
    }

    public void untrack(Block block) {
        Pos pos = pos(block);
        data.remove(pos);
        block.getChunk().getPersistentDataContainer().remove(key(pos));
    }

    public Collection<Pos> positions() {
        return List.copyOf(data.keySet());
    }

    /** 区块加载时，把 PDC 里的记录读回内存索引 */
    public void loadChunk(Chunk chunk) {
        PersistentDataContainer pdc = chunk.getPersistentDataContainer();
        UUID world = chunk.getWorld().getUID();
        for (NamespacedKey namespacedKey : pdc.getKeys()) {
            String name = namespacedKey.getKey();
            if (!name.startsWith(PREFIX)) {
                continue;
            }
            byte[] bytes = pdc.get(namespacedKey, PersistentDataType.BYTE_ARRAY);
            if (bytes == null) {
                continue;
            }
            String[] parts = name.substring(PREFIX.length()).split("\\.");
            if (parts.length != 3) {
                continue;
            }
            try {
                data.put(new Pos(world,
                                Integer.parseInt(parts[0]),
                                Integer.parseInt(parts[1]),
                                Integer.parseInt(parts[2])),
                        bytes);
            } catch (NumberFormatException ignored) {
                // 坏数据直接跳过
            }
        }
    }

    /** 区块卸载时释放内存（PDC 里的数据仍然在） */
    public void unloadChunk(Chunk chunk) {
        UUID world = chunk.getWorld().getUID();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        data.keySet().removeIf(pos -> pos.world().equals(world)
                && (pos.x() >> 4) == chunkX
                && (pos.z() >> 4) == chunkZ);
    }

    private Pos pos(Block block) {
        return new Pos(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ());
    }

    private NamespacedKey key(Pos pos) {
        return new NamespacedKey(plugin, PREFIX + pos.x() + "." + pos.y() + "." + pos.z());
    }
}
