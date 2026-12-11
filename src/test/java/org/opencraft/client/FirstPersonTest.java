package org.opencraft.client;

import java.util.Arrays;
import java.awt.image.DataBufferInt;
import org.junit.jupiter.api.Test;
import org.opencraft.block.Block;
import org.opencraft.world.World;
import static org.junit.jupiter.api.Assertions.*;

class FirstPersonTest {
    @Test
    void crosshairFindsTheNearFaceAcrossAChunkBoundaryAndHonorsReach() {
        World world = new World(42);
        world.setBlock(-17, 15, -1, Block.LOG);
        VoxelRay ray = new VoxelRay();
        assertFalse(ray.cast(world, -14.5, 15.5, -0.5, -1, 0, 0, 1));
        assertTrue(ray.cast(world, -14.5, 15.5, -0.5, -1, 0, 0, 6));
        assertEquals(Block.LOG, ray.block);
        assertEquals(-17, ray.x);
        assertEquals(1, ray.nx);
        assertEquals(1.5, ray.distance);
        assertTrue(ray.cast(world, -16.5, 18, -0.5, 0, -1, 0, 6));
        assertEquals(1, ray.ny);
        assertEquals(2, ray.distance);
    }

    @Test
    void playerCanWalkAcrossASeamAndJumpOntoABlock() {
        World world = new World(42);
        for (int z = -3; z < 5; z++) {
            world.setBlock(0, 13, z, Block.STONE);
            world.setBlock(0, 14, z, Block.AIR);
            world.setBlock(0, 15, z, Block.AIR);
        }
        world.setBlock(0, 14, 1, Block.LOG);
        Player player = new Player();
        player.x = 0.5;
        player.y = 14;
        player.z = -2.5;
        for (int i = 0; i < 180; i++) {
            player.move(world, 1.0 / 120, 1, 0, false);
        }
        assertTrue(player.z > 0 && player.z < 1);
        assertEquals(14, player.y);
        for (int i = 0; i < 50; i++) {
            player.move(world, 1.0 / 120, 1, 0, i == 0);
        }
        assertTrue(player.z > 1);
        for (int i = 0; i < 120; i++) {
            player.move(world, 1.0 / 120, 0, 0, false);
        }
        assertEquals(15, player.y);
    }

    @Test
    void flatAndTexturedViewsRenderAndTurningChangesTheScene() {
        for (Block block : Block.values()) {
            if (block != Block.AIR) {
                for (int normalY = -1; normalY <= 1; normalY++) {
                    BlockTiles.face(block, normalY).sample(0.5, 0.5, 0);
                }
            }
        }
        World world = new World(42);
        Player player = new Player();
        player.spawn(world);
        VoxelRenderer renderer = new VoxelRenderer();
        int[] textured = frame(renderer, world, player, false);
        assertFalse(Arrays.equals(textured, frame(renderer, world, player, true)));
        player.look(0.9, 0.2);
        assertFalse(Arrays.equals(textured, frame(renderer, world, player, false)));
    }

    private static int[] frame(VoxelRenderer renderer, World world, Player player, boolean flat) {
        var buffer = renderer.render(world, player, 96, 64, flat).getRaster().getDataBuffer();
        return ((DataBufferInt) buffer).getData().clone();
    }
}
