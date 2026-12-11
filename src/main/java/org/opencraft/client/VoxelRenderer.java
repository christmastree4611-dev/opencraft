package org.opencraft.client;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Random;
import org.opencraft.world.World;

/** A perspective voxel renderer that needs only the standard Java desktop runtime. */
final class VoxelRenderer {
    static final double REACH = 6;
    private static final double FAR = 60;
    private static final int HORIZON = 0xc6ddd9;
    private static final int CLOUD_SIZE = 128;
    private final boolean[] clouds = makeClouds();
    private final VoxelRay ray = new VoxelRay();
    private final VoxelRay target = new VoxelRay();
    private BufferedImage frame;
    private int[] pixels;

    BufferedImage render(World world, Player player, int width, int height, boolean flat) {
        if (frame == null || frame.getWidth() != width || frame.getHeight() != height) {
            frame = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            pixels = ((DataBufferInt) frame.getRaster().getDataBuffer()).getData();
        }
        double eye = player.y + Player.EYE;
        double sy = Math.sin(player.yaw), cy = Math.cos(player.yaw);
        double sp = Math.sin(player.pitch), cp = Math.cos(player.pitch);
        double focal = height * 0.5 / Math.tan(Math.toRadians(34));
        boolean aiming = target.cast(world, player.x, eye, player.z, sy * cp, sp, cy * cp, REACH);
        for (int row = 0; row < height; row++) {
            double up = (height * 0.5 - row - 0.5) / focal;
            double dy = sp + up * cp;
            double forward = cp - up * sp;
            for (int col = 0; col < width; col++) {
                double right = (col + 0.5 - width * 0.5) / focal;
                double dx = sy * forward + cy * right;
                double dz = cy * forward - sy * right;
                int color;
                if (ray.cast(world, player.x, eye, player.z, dx, dy, dz, FAR)) {
                    boolean selected = aiming && ray.x == target.x && ray.y == target.y && ray.z == target.z;
                    color = surface(world, player, dx, dy, dz, focal, flat, selected);
                } else {
                    color = sky(player, dx, dy, dz);
                }
                pixels[row * width + col] = color;
            }
        }
        return frame;
    }

    private int surface(World world, Player p, double dx, double dy, double dz, double focal,
                        boolean flat, boolean selected) {
        double wx = p.x + ray.distance * dx;
        double wy = p.y + Player.EYE + ray.distance * dy;
        double wz = p.z + ray.distance * dz;
        double u = fraction(ray.nx == 0 ? wx : wz);
        double v = ray.ny == 0 ? 1 - fraction(wy) : fraction(wz);
        var tile = BlockTiles.face(ray.block, ray.ny);
        int rgb = tile.color;
        if (!flat) {
            double incidence = Math.abs(dx * ray.nx + dy * ray.ny + dz * ray.nz);
            double footprint = 16 * ray.distance / (focal * Math.max(0.035, incidence));
            int level = footprint < 1.5 ? 0 : footprint < 3 ? 1 : footprint < 6 ? 2 : 3;
            rgb = tile.sample(u, v, level);
        }
        int light = ray.ny > 0 ? 256 : ray.ny < 0 ? 145 : ray.nx != 0 ? 216 : 183;
        if (world.surfaceHeight(ray.x, ray.z) > ray.y || world.surfaceHeight(ray.x - 1, ray.z + 1) > ray.y + 2) {
            light = light * 4 / 5;
        }
        rgb = (((rgb & 0xff00ff) * light >>> 8) & 0xff00ff) | (((rgb & 0xff00) * light >>> 8) & 0xff00);
        if (selected && Math.min(Math.min(u, 1 - u), Math.min(v, 1 - v)) < 0.018) {
            rgb = mix(rgb, 0xffe7ad, 185);
        }
        double haze = ray.distance / FAR;
        return mix(rgb, HORIZON, (int) (254 * haze * haze * haze));
    }

    private int sky(Player p, double dx, double dy, double dz) {
        if (dy <= 0.008) {
            return HORIZON;
        }
        double elevation = dy / Math.sqrt(dx * dx + dy * dy + dz * dz);
        int sky = mix(HORIZON, 0x679fd0, (int) Math.min(255, elevation * 380));
        double sun = Math.max(Math.abs(dx / dy + 1.35), Math.abs(dz / dy - 1.6));
        if (sun < 0.13) {
            sky = 0xfff2c8;
        }
        double t = (38 - p.y - Player.EYE) / dy;
        int x = (int) Math.floor((p.x + dx * t) / 4);
        int z = (int) Math.floor((p.z + dz * t) / 4);
        if (cloud(x, z)) {
            int cloud = cloud(x - 1, z + 1) ? 0xf3f1df : 0xdfebea;
            sky = mix(sky, cloud, (int) Math.min(233, elevation * 720));
        }
        return sky;
    }

    private boolean cloud(int x, int z) {
        return clouds[(z & (CLOUD_SIZE - 1)) * CLOUD_SIZE + (x & (CLOUD_SIZE - 1))];
    }

    private static boolean[] makeClouds() {
        var random = new Random(536);
        boolean[] mask = new boolean[CLOUD_SIZE * CLOUD_SIZE];
        for (int i = 0; i < 90; i++) {
            int x = random.nextInt(CLOUD_SIZE), z = random.nextInt(CLOUD_SIZE);
            int width = 3 + random.nextInt(10), depth = 2 + random.nextInt(5);
            for (int dz = 0; dz < depth; dz++) {
                for (int dx = 0; dx < width; dx++) {
                    mask[((z + dz) % CLOUD_SIZE) * CLOUD_SIZE + (x + dx) % CLOUD_SIZE] = true;
                }
            }
        }
        return mask;
    }

    private static double fraction(double value) {
        return value - Math.floor(value);
    }

    private static int mix(int a, int b, int amount) {
        int inverse = 256 - amount;
        return ((((a & 0xff00ff) * inverse + (b & 0xff00ff) * amount) >>> 8) & 0xff00ff)
                | ((((a & 0xff00) * inverse + (b & 0xff00) * amount) >>> 8) & 0xff00);
    }
}
