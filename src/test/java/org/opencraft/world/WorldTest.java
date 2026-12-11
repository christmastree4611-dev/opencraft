package org.opencraft.world;

import org.junit.jupiter.api.Test;
import org.opencraft.block.Block;
import static org.junit.jupiter.api.Assertions.*;

class WorldTest {
    @Test
    void canopyOverhangsIntoIndependentlyGeneratedNegativeChunk() {
        // This seed has a trunk on the first X column of chunk (-1, -1).
        Chunk west = TerrainGenerator.generate(42, -2, -1);
        Chunk east = TerrainGenerator.generate(42, -1, -1);
        assertEquals(Block.LOG, east.getBlock(0, 10, 1));
        assertEquals(Block.LEAVES, west.getBlock(15, 10, 1));
        assertEquals(Block.LEAVES, west.getBlock(14, 10, 1));
    }

    @Test
    void editsAndSeededTerrainSurviveCacheEviction() {
        World world = new World(42);
        int x = -17, z = -1;
        int ground = world.surfaceHeight(x, z);
        Block below = world.getBlock(x, ground - 1, z);
        world.setBlock(x, ground, z, Block.AIR);
        world.setBlock(x + 1, 15, z, Block.LOG);
        for (int i = 1; i <= 80; i++) {
            world.getBlock(x + i * 256, ground, z - i * 256);
            world.getBlock(x + 1 + i * 256, 15, z - i * 256);
        }
        assertEquals(ground - 1, world.surfaceHeight(x, z));
        assertEquals(below, world.getBlock(x, ground - 1, z));
        assertEquals(Block.AIR, world.getBlock(x, ground, z));
        assertEquals(Block.LOG, world.getBlock(x + 1, 15, z));
        assertEquals(15, world.surfaceHeight(x + 1, z));
        assertEquals(ground, new World(42).surfaceHeight(x, z));
    }

    @Test
    void distantChunksAreRepeatableAndVaryAcrossCoordinatesAndSeeds() {
        int cx = -62501, cz = 80003;
        String terrain = heights(TerrainGenerator.generate(11, cx, cz));
        assertEquals(terrain, heights(TerrainGenerator.generate(11, cx, cz)));
        assertNotEquals(terrain, heights(TerrainGenerator.generate(11, cx + 1, cz)));
        assertNotEquals(terrain, heights(TerrainGenerator.generate(12, cx, cz)));
    }

    private static String heights(Chunk chunk) {
        StringBuilder result = new StringBuilder();
        for (int z = 0; z < Chunk.SIZE; z++) {
            for (int x = 0; x < Chunk.SIZE; x++) {
                result.append(Character.forDigit(chunk.surfaceHeight(x, z), 16));
            }
        }
        return result.toString();
    }
}
