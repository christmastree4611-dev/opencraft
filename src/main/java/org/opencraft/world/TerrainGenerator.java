package org.opencraft.world;

import java.util.concurrent.ThreadLocalRandom;
import org.opencraft.block.Block;

/** Samples world coordinates so adjacent chunks agree regardless of load order. */
public final class TerrainGenerator {
    private static final int TREE_SPACING = 11;
    private static final int CROWN_RADIUS = 2;

    private TerrainGenerator() {}

    public static long randomSeed() {
        return ThreadLocalRandom.current().nextLong();
    }

    public static Chunk generate(long seed) {
        return generate(seed, 0, 0);
    }

    public static Chunk generate(long seed, int chunkX, int chunkZ) {
        Chunk chunk = new Chunk();
        long left = (long) chunkX * Chunk.SIZE;
        long near = (long) chunkZ * Chunk.SIZE;
        for (int z = 0; z < Chunk.SIZE; z++) {
            for (int x = 0; x < Chunk.SIZE; x++) {
                int surface = groundHeight(seed, left + x, near + z);
                for (int y = 0; y <= surface; y++) {
                    Block block = y == surface ? Block.MOSS : y >= surface - 2 ? Block.SOIL : Block.STONE;
                    chunk.setBlock(x, y, z, block);
                }
            }
        }

        // Include roots just outside the chunk: their leaves can overhang its edge.
        for (long gz = treeCell(near - CROWN_RADIUS); gz <= treeCell(near + Chunk.SIZE - 1 + CROWN_RADIUS); gz++) {
            for (long gx = treeCell(left - CROWN_RADIUS); gx <= treeCell(left + Chunk.SIZE - 1 + CROWN_RADIUS); gx++) {
                long bits = hash(seed ^ 0x53ab12L, gx, gz);
                if ((bits & 7) < 3) {
                    continue;
                }
                long rootX = gx * TREE_SPACING + 2 + ((bits >>> 3) & 7);
                long rootZ = gz * TREE_SPACING + 2 + ((bits >>> 6) & 7);
                int base = groundHeight(seed, rootX, rootZ);
                plantTree(chunk, (int) (rootX - left), base, (int) (rootZ - near),
                        4 + (int) ((bits >>> 9) & 1));
            }
        }
        return chunk;
    }

    private static long treeCell(long coordinate) {
        return Math.floorDiv(coordinate, TREE_SPACING);
    }

    private static void plantTree(Chunk chunk, int x, int base, int z, int height) {
        int crown = base + height;
        for (int y = crown - 1; y <= crown + 1; y++) {
            int radius = y == crown + 1 ? 1 : CROWN_RADIUS;
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    if (Math.abs(dx) + Math.abs(dz) <= radius + (radius == 2 ? 1 : 0)) {
                        putInside(chunk, x + dx, y, z + dz, Block.LEAVES);
                    }
                }
            }
        }
        for (int y = base + 1; y <= crown; y++) {
            putInside(chunk, x, y, z, Block.LOG);
        }
    }

    private static void putInside(Chunk chunk, int x, int y, int z, Block block) {
        if (x >= 0 && x < Chunk.SIZE && z >= 0 && z < Chunk.SIZE) {
            chunk.setBlock(x, y, z, block);
        }
    }

    private static int groundHeight(long seed, long x, long z) {
        return 2 + (int) Math.round(5 * noise(seed, x, z, 28) + 2 * noise(~seed, x, z, 9));
    }

    private static double noise(long seed, long x, long z, int scale) {
        long gx = Math.floorDiv(x, scale);
        long gz = Math.floorDiv(z, scale);
        double u = smooth(Math.floorMod(x, scale) / (double) scale);
        double v = smooth(Math.floorMod(z, scale) / (double) scale);
        double a = value(seed, gx, gz) * (1 - u) + value(seed, gx + 1, gz) * u;
        double b = value(seed, gx, gz + 1) * (1 - u) + value(seed, gx + 1, gz + 1) * u;
        return a * (1 - v) + b * v;
    }

    private static double smooth(double t) {
        return t * t * (3 - 2 * t);
    }

    private static double value(long seed, long x, long z) {
        return (hash(seed, x, z) >>> 11) * 0x1.0p-53;
    }

    private static long hash(long seed, long x, long z) {
        long n = seed ^ (x * 0x9e3779b97f4a7c15L) ^ (z * 0x632be59bd9b4e019L);
        n = (n ^ (n >>> 30)) * 0xbf58476d1ce4e5b9L;
        n = (n ^ (n >>> 27)) * 0x94d049bb133111ebL;
        return n ^ (n >>> 31);
    }
}
