package org.opencraft.client;

import org.opencraft.block.Block;
import org.opencraft.world.Chunk;
import org.opencraft.world.World;

/** Walks voxel boundaries in distance order. Reused for rendering and picking. */
final class VoxelRay {
    int x, y, z;
    int nx, ny, nz;
    double distance;
    Block block;

    boolean cast(World world, double ox, double oy, double oz,
                 double dx, double dy, double dz, double limit) {
        int x = (int) Math.floor(ox);
        int y = (int) Math.floor(oy);
        int z = (int) Math.floor(oz);
        int sx = dx < 0 ? -1 : 1;
        int sy = dy < 0 ? -1 : 1;
        int sz = dz < 0 ? -1 : 1;
        double strideX = Math.abs(1 / dx);
        double strideY = Math.abs(1 / dy);
        double strideZ = Math.abs(1 / dz);
        double tx = dx == 0 ? Double.POSITIVE_INFINITY : (x - ox + (sx > 0 ? 1 : 0)) / dx;
        double ty = dy == 0 ? Double.POSITIVE_INFINITY : (y - oy + (sy > 0 ? 1 : 0)) / dy;
        double tz = dz == 0 ? Double.POSITIVE_INFINITY : (z - oz + (sz > 0 ? 1 : 0)) / dz;
        double distance = 0;
        int axis = -1;
        while (distance <= limit) {
            if ((y >= Chunk.SIZE && dy >= 0) || (y < 0 && dy <= 0)) {
                break;
            }
            Block material = world.getBlock(x, y, z);
            if (material != Block.AIR) {
                this.x = x;
                this.y = y;
                this.z = z;
                this.distance = distance;
                block = material;
                nx = axis == 0 ? -sx : 0;
                ny = axis == 1 ? -sy : 0;
                nz = axis == 2 ? -sz : 0;
                return true;
            }
            if (tx <= ty && tx <= tz) {
                distance = tx;
                tx += strideX;
                x += sx;
                axis = 0;
            } else if (ty <= tz) {
                distance = ty;
                ty += strideY;
                y += sy;
                axis = 1;
            } else {
                distance = tz;
                tz += strideZ;
                z += sz;
                axis = 2;
            }
        }
        block = Block.AIR;
        return false;
    }
}
