package org.opencraft.world;

import java.util.Arrays;
import java.util.Objects;
import org.opencraft.block.Block;

/** A fixed-size volume with zero-based local coordinates. */
public final class Chunk {
    public static final int SIZE = 16;

    private final Block[] blocks = new Block[SIZE * SIZE * SIZE];

    public Chunk() {
        Arrays.fill(blocks, Block.AIR);
    }

    public Block getBlock(int x, int y, int z) {
        return blocks[index(x, y, z)];
    }

    public void setBlock(int x, int y, int z, Block block) {
        blocks[index(x, y, z)] = Objects.requireNonNull(block, "block");
    }

    /** Returns the highest occupied Y coordinate, or -1 for an empty column. */
    public int surfaceHeight(int x, int z) {
        for (int y = SIZE - 1; y >= 0; y--) {
            if (getBlock(x, y, z) != Block.AIR) {
                return y;
            }
        }
        return -1;
    }

    private static int index(int x, int y, int z) {
        Objects.checkIndex(x, SIZE);
        Objects.checkIndex(y, SIZE);
        Objects.checkIndex(z, SIZE);
        return (y * SIZE + z) * SIZE + x;
    }
}
