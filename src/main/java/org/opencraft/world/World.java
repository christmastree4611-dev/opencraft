package org.opencraft.world;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.opencraft.block.Block;

/** A bounded, wrapping chunk cache. Only edited voxels need to survive eviction. */
public final class World {
    private static final int CACHE_WIDTH = 16;
    private final Chunk[] chunks = new Chunk[CACHE_WIDTH * CACHE_WIDTH];
    private final long[] keys = new long[chunks.length];
    private final Map<Long, Map<Integer, Block>> edits = new HashMap<>();
    private final long seed;

    public World(long seed) {
        this.seed = seed;
    }

    public Block getBlock(int x, int y, int z) {
        if (y < 0 || y >= Chunk.SIZE) {
            return Block.AIR;
        }
        Chunk chunk = chunkAt(x >> Chunk.SHIFT, z >> Chunk.SHIFT);
        return chunk.getBlock(x & Chunk.MASK, y, z & Chunk.MASK);
    }

    public int surfaceHeight(int x, int z) {
        return chunkAt(x >> Chunk.SHIFT, z >> Chunk.SHIFT)
                .surfaceHeight(x & Chunk.MASK, z & Chunk.MASK);
    }

    public void setBlock(int x, int y, int z, Block block) {
        Objects.checkIndex(y, Chunk.SIZE);
        Objects.requireNonNull(block);
        int cx = x >> Chunk.SHIFT;
        int cz = z >> Chunk.SHIFT;
        int lx = x & Chunk.MASK;
        int lz = z & Chunk.MASK;
        Chunk chunk = chunkAt(cx, cz);
        if (chunk.getBlock(lx, y, lz) != block) {
            chunk.setBlock(lx, y, lz, block);
            edits.computeIfAbsent(key(cx, cz), ignored -> new HashMap<>())
                    .put((y * Chunk.SIZE + lz) * Chunk.SIZE + lx, block);
        }
    }

    private Chunk chunkAt(int cx, int cz) {
        int slot = (cz & (CACHE_WIDTH - 1)) * CACHE_WIDTH + (cx & (CACHE_WIDTH - 1));
        long key = key(cx, cz);
        Chunk chunk = chunks[slot];
        if (chunk != null && keys[slot] == key) {
            return chunk;
        }
        chunk = TerrainGenerator.generate(seed, cx, cz);
        var changes = edits.get(key);
        if (changes != null) {
            for (var entry : changes.entrySet()) {
                int i = entry.getKey();
                chunk.setBlock(i % Chunk.SIZE, i / (Chunk.SIZE * Chunk.SIZE), i / Chunk.SIZE % Chunk.SIZE, entry.getValue());
            }
        }
        keys[slot] = key;
        chunks[slot] = chunk;
        return chunk;
    }

    private static long key(int cx, int cz) {
        return ((long) cx << 32) | Integer.toUnsignedLong(cz);
    }
}
