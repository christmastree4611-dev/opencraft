package org.opencraft.client;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import javax.imageio.ImageIO;
import org.opencraft.block.Block;

final class BlockTiles {
    enum Tile {
        MOSS("moss", 0x617f45), MOSS_SIDE("moss_side", 0x856849), SOIL("soil", 0x895b40),
        STONE("stone", 0x797f86), BARK("log", 0x805538), RINGS("log_end", 0xb98b59),
        LEAVES("leaves", 0x49733e);

        final String file;
        final int color;
        BufferedImage image;
        private final int[][] pixels = new int[4][];

        Tile(String file, int color) {
            this.file = file;
            this.color = color;
        }

        int sample(double u, double v, int level) {
            if (image == null) {
                load();
            }
            int size = 16 >> level;
            int x = (int) (u * size) & (size - 1);
            int y = (int) (v * size) & (size - 1);
            return pixels[level][y * size + x];
        }

        private void load() {
            String path = "/textures/" + file + ".png";
            try (var stream = BlockTiles.class.getResourceAsStream(path)) {
                if (stream == null) {
                    throw new IOException("Missing block texture " + path);
                }
                image = ImageIO.read(stream);
                if (image == null || image.getWidth() != 16 || image.getHeight() != 16) {
                    throw new IOException("Invalid block texture " + path);
                }
                pixels[0] = image.getRGB(0, 0, 16, 16, null, 0, 16);
                for (int level = 1; level < pixels.length; level++) {
                    int size = 16 >> level;
                    int[] src = pixels[level - 1];
                    int[] dst = pixels[level] = new int[size * size];
                    for (int y = 0; y < size; y++) {
                        for (int x = 0; x < size; x++) {
                            int i = (y * 2) * (size * 2) + x * 2;
                            int rgb = 0;
                            for (int shift = 0; shift <= 16; shift += 8) {
                                int sum = ((src[i] >> shift) & 255) + ((src[i + 1] >> shift) & 255)
                                        + ((src[i + size * 2] >> shift) & 255) + ((src[i + size * 2 + 1] >> shift) & 255);
                                rgb |= (sum / 4) << shift;
                            }
                            dst[y * size + x] = rgb;
                        }
                    }
                }
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
        }
    }

    static Tile face(Block block, int normalY) {
        return switch (block) {
            case MOSS -> normalY > 0 ? Tile.MOSS : normalY < 0 ? Tile.SOIL : Tile.MOSS_SIDE;
            case SOIL -> Tile.SOIL;
            case STONE -> Tile.STONE;
            case LOG -> normalY == 0 ? Tile.BARK : Tile.RINGS;
            case LEAVES -> Tile.LEAVES;
            case AIR -> throw new IllegalArgumentException("Air has no faces");
        };
    }

    static void paint(Graphics2D graphics, Block block, int x, int y, int size, boolean flat) {
        Tile tile = face(block, block == Block.LOG ? 0 : 1);
        if (flat) {
            graphics.setColor(new Color(tile.color));
            graphics.fillRect(x, y, size, size);
        } else {
            if (tile.image == null) {
                tile.load();
            }
            graphics.drawImage(tile.image, x, y, size, size, null);
        }
    }
}
