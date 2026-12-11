package org.opencraft.world;

import java.util.Arrays;
import java.util.Objects;
import org.opencraft.block.Block;

/** A fixed-size volume with zero-based local coordinates. */
public final class Chunk {
    static final int SHIFT = 4;
    public static final int SIZE = 1 << SHIFT;
    static final int MASK = SIZE - 1;

    private final Block[] blocks = new Block[SIZE * SIZE * SIZE];

    private final byte[] heights = new byte[SIZE * SIZE];

    public Chunk() {
        Arrays.fill(blocks, Block.AIR);
        Arrays.fill(heights, (byte) -1);
    }

    public Block getBlock(int x, int y, int z) {
        return blocks[index(x, y, z)];
    }

    public void setBlock(int x, int y, int z, Block block) {
        blocks[index(x, y, z)] = Objects.requireNonNull(block, "block");
        int column = z * SIZE + x;
        if (block != Block.AIR && y > heights[column]) {
            heights[column] = (byte) y;
        } else if (block == Block.AIR && y == heights[column]) {
            while (--y >= 0 && getBlock(x, y, z) == Block.AIR) {
                // Find the newly exposed surface.
            }
            heights[column] = (byte) y;
        }
    }

    /** Returns the highest occupied Y coordinate, or -1 for an empty column. */
    public int surfaceHeight(int x, int z) {
        return heights[Objects.checkIndex(z, SIZE) * SIZE + Objects.checkIndex(x, SIZE)];
    }

    private static int index(int x, int y, int z) {
        Objects.checkIndex(x, SIZE);
        Objects.checkIndex(y, SIZE);
        Objects.checkIndex(z, SIZE);
        return (y * SIZE + z) * SIZE + x;
    }
}
