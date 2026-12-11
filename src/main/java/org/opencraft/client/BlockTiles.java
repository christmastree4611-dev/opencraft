package org.opencraft.client;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import org.opencraft.block.Block;

final class BlockTiles {
    private static final Map<Block, Color> COLORS = Map.of(
            Block.MOSS, new Color(95, 127, 65),
            Block.SOIL, new Color(137, 91, 64),
            Block.STONE, new Color(121, 127, 134));

    private final Map<Block, BufferedImage> images = new EnumMap<>(Block.class);

    void paint(Graphics2D graphics, Block block, int x, int y, int size, boolean flat) {
        if (block == Block.AIR) {
            return;
        }
        if (flat) {
            graphics.setColor(COLORS.get(block));
            graphics.fillRect(x, y, size, size);
        } else {
            graphics.drawImage(images.computeIfAbsent(block, BlockTiles::load), x, y, size, size, null);
        }
    }

    private static BufferedImage load(Block block) {
        String path = "/textures/" + block.name().toLowerCase(Locale.ROOT) + ".png";
        try (var stream = BlockTiles.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IOException("Missing block texture " + path);
            }
            BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                throw new IOException("Invalid block texture " + path);
            }
            return image;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
