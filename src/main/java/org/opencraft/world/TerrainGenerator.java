package org.opencraft.world;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import org.opencraft.block.Block;

/** Builds the starter chunk from a repeatable seed. */
public final class TerrainGenerator {
    private TerrainGenerator() {}

    public static long randomSeed() {
        return ThreadLocalRandom.current().nextLong();
    }

    public static Chunk generate(long seed) {
        Chunk chunk = new Chunk();
        Random random = new Random(seed);

        for (int z = 0; z < Chunk.SIZE; z++) {
            for (int x = 0; x < Chunk.SIZE; x++) {
                int surface = 5 + random.nextInt(4);
                for (int y = 0; y < surface - 2; y++) {
                    chunk.setBlock(x, y, z, Block.STONE);
                }
                chunk.setBlock(x, surface - 2, z, Block.SOIL);
                chunk.setBlock(x, surface - 1, z, Block.SOIL);
                chunk.setBlock(x, surface, z, Block.MOSS);
            }
        }
        return chunk;
    }
}
