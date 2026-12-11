package org.opencraft;

import java.awt.GraphicsEnvironment;
import org.opencraft.client.TerrainPreview;
import org.opencraft.world.Chunk;
import org.opencraft.world.TerrainGenerator;

public final class OpenCraft {
    private OpenCraft() {}

    public static void main(String[] args) {
        boolean preview = false;
        boolean flat = false;
        Long seed = null;
        try {
            for (String arg : args) {
                if (arg.equals("--preview") && !preview) {
                    preview = true;
                } else if (arg.equals("--flat") && !flat) {
                    flat = true;
                } else if (seed == null) {
                    seed = Long.parseLong(arg);
                } else {
                    throw new IllegalArgumentException();
                }
            }
            if (flat && !preview) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException exception) {
            System.err.println("Usage: java -jar opencraft-0.1.0-SNAPSHOT.jar [--preview [--flat]] [integer seed]");
            System.exit(2);
            return;
        }

        long worldSeed = seed == null ? TerrainGenerator.randomSeed() : seed;
        if (preview) {
            if (GraphicsEnvironment.isHeadless()) {
                System.err.println("The terrain preview needs a desktop display. Run without --preview for a terminal heightmap.");
                System.exit(2);
                return;
            }
            TerrainPreview.open(worldSeed, flat);
        } else {
            printHeightmap(worldSeed);
        }
    }

    private static void printHeightmap(long seed) {
        Chunk chunk = TerrainGenerator.generate(seed);
        System.out.printf("OpenCraft | seed %d | terrain height%n", seed);
        for (int z = 0; z < Chunk.SIZE; z++) {
            StringBuilder row = new StringBuilder(Chunk.SIZE);
            for (int x = 0; x < Chunk.SIZE; x++) {
                int y = chunk.surfaceHeight(x, z);
                row.append(y < 0 ? '.' : Character.forDigit(y, 16));
            }
            System.out.println(row);
        }
    }
}
