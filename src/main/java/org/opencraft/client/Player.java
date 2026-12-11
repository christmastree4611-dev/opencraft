package org.opencraft.client;

import org.opencraft.block.Block;
import org.opencraft.world.World;

/** Position is measured at the player's feet. Yaw zero faces positive Z. */
final class Player {
    static final double EYE = 1.62;
    private static final double HEIGHT = 1.8;
    private static final double RADIUS = 0.29;

    double x, y, z;
    double yaw, pitch;
    private double velocityY;
    private boolean grounded;

    void spawn(World world) {
        // Find grass with clear headroom, even when the origin is in a grove.
        int sx = 0, sz = 0;
        double best = Double.POSITIVE_INFINITY;
        for (int dz = -8; dz <= 8; dz++) {
            for (int dx = -8; dx <= 8; dx++) {
                int top = world.surfaceHeight(dx, dz);
                double distance = dx * dx + dz * dz;
                if (distance < best && world.getBlock(dx, top, dz) == Block.MOSS) {
                    best = distance;
                    sx = dx;
                    sz = dz;
                }
            }
        }
        x = sx + 0.5;
        z = sz + 0.5;
        y = world.surfaceHeight(sx, sz) + 1;
        velocityY = 0;
        grounded = true;
        yaw = 0.35;
        pitch = -0.07;
        // Frame a nearby tree when entering a new world.
        best = Double.POSITIVE_INFINITY;
        for (int dz = -18; dz <= 18; dz++) {
            for (int dx = -18; dx <= 18; dx++) {
                int top = world.surfaceHeight(sx + dx, sz + dz);
                if (world.getBlock(sx + dx, top - 1, sz + dz) != Block.LOG) {
                    continue;
                }
                double score = Math.abs(Math.hypot(dx, dz) - 15);
                if (score < best) {
                    best = score;
                    yaw = Math.atan2(dx, dz) + 0.25;
                }
            }
        }
    }

    void look(double horizontal, double vertical) {
        yaw = Math.IEEEremainder(yaw + horizontal, 2 * Math.PI);
        pitch = Math.max(-1.55, Math.min(1.55, pitch + vertical));
    }

    void move(World world, double dt, int forward, int right, boolean jump) {
        double speed = 4.8 * dt / Math.max(1, Math.hypot(forward, right));
        double nextX = x + (Math.sin(yaw) * forward + Math.cos(yaw) * right) * speed;
        double nextZ = z + (Math.cos(yaw) * forward - Math.sin(yaw) * right) * speed;
        if (!blocked(world, nextX, y, z)) {
            x = nextX;
        }
        if (!blocked(world, x, y, nextZ)) {
            z = nextZ;
        }
        if (grounded && jump) {
            velocityY = 7.7;
        }
        velocityY = Math.max(-28, velocityY - 21 * dt);
        double nextY = y + velocityY * dt;
        grounded = false;
        if (blocked(world, x, nextY, z)) {
            grounded = velocityY < 0;
            y = grounded ? Math.floor(nextY) + 1 : Math.floor(nextY + HEIGHT) - HEIGHT;
            velocityY = 0;
        } else {
            y = nextY;
        }
        if (y < -5) {
            spawn(world);
        }
    }

    boolean overlaps(int bx, int by, int bz) {
        return x + RADIUS > bx && x - RADIUS < bx + 1 && y + HEIGHT > by && y < by + 1
                && z + RADIUS > bz && z - RADIUS < bz + 1;
    }

    private static boolean blocked(World world, double x, double y, double z) {
        for (int bz = (int) Math.floor(z - RADIUS); bz <= Math.floor(z + RADIUS); bz++) {
            for (int bx = (int) Math.floor(x - RADIUS); bx <= Math.floor(x + RADIUS); bx++) {
                for (int by = (int) Math.floor(y); by <= Math.floor(y + HEIGHT - 1e-8); by++) {
                    if (world.getBlock(bx, by, bz) != Block.AIR) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
