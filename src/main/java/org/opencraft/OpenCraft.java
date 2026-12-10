package org.opencraft;

import org.opencraft.block.Block;
import org.opencraft.world.Chunk;
import org.opencraft.world.TerrainGenerator;

public final class OpenCraft {
    private OpenCraft() {}

    public static void main(String[] args) {
        long seed = 42;
        try {
            if (args.length > 1) {
                throw new IllegalArgumentException();
            }
            if (args.length == 1) {
                seed = Long.parseLong(args[0]);
            }
        } catch (IllegalArgumentException exception) {
            System.err.println("Usage: java -jar opencraft-0.1.0-SNAPSHOT.jar [integer seed]");
            System.exit(2);
            return;
        }

        Chunk chunk = TerrainGenerator.generate(seed);
        System.out.printf("OpenCraft | seed %d | terrain height%n", seed);
        for (int z = 0; z < Chunk.SIZE; z++) {
            StringBuilder row = new StringBuilder(Chunk.SIZE);
            for (int x = 0; x < Chunk.SIZE; x++) {
                int y = Chunk.SIZE - 1;
                while (y >= 0 && chunk.getBlock(x, y, z) == Block.AIR) {
                    y--;
                }
                row.append(y < 0 ? '.' : Character.forDigit(y, 16));
            }
            System.out.println(row);
        }
    }
}
