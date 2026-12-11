package org.opencraft.client;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.Serial;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import org.opencraft.block.Block;
import org.opencraft.world.Chunk;
import org.opencraft.world.TerrainGenerator;

public final class TerrainPreview extends JPanel {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Block[] SLOTS = {Block.MOSS, Block.SOIL, Block.STONE};
    private static final int MARGIN = 24;
    private static final int BOARD_TOP = 60;
    private static final int SLOT_WIDTH = 68;
    private static final int SLOT_HEIGHT = 48;
    private static final int SLOT_GAP = 5;
    private static final int HOTBAR_BOTTOM = 42;
    private static final Color BACKGROUND = new Color(25, 30, 31);
    private static final Color EMPTY = new Color(34, 42, 42);
    private static final Color TEXT = new Color(235, 238, 227);
    private static final Color MUTED = new Color(165, 178, 172);
    private static final Color ACCENT = new Color(244, 194, 104);
    private static final Font HUD_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);

    private final BlockTiles tiles = new BlockTiles();
    private Chunk chunk;
    private long seed;
    private boolean flat;
    private int selected;
    private Point pointer;

    TerrainPreview(long seed, boolean flat) {
        this.flat = flat;
        setBackground(BACKGROUND);
        setPreferredSize(new Dimension(640, 670));
        regenerate(seed);

        for (int slot = 0; slot < SLOTS.length; slot++) {
            int index = slot;
            bind(Integer.toString(slot + 1), () -> selected = index);
        }
        bind("T", () -> this.flat = !this.flat);
        bind("N", () -> regenerate(TerrainGenerator.randomSeed()));

        var mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                pointer = event.getPoint();
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                pointer = null;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent event) {
                pointer = event.getPoint();
                handleClick(event);
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public static void open(long seed, boolean flat) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("OpenCraft");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setContentPane(new TerrainPreview(seed, flat));
            window.setMinimumSize(new Dimension(450, 490));
            window.pack();
            window.setLocationByPlatform(true);
            window.setVisible(true);
        });
    }

    private void regenerate(long seed) {
        this.seed = seed;
        chunk = TerrainGenerator.generate(seed);
    }

    private void bind(String key, Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getActionMap().put(key, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
                repaint();
            }
        });
    }

    private Rectangle boardBounds() {
        int height = hotbarBounds(0).y - BOARD_TOP - MARGIN;
        int tileSize = Math.max(1, Math.min(getWidth() - 2 * MARGIN, height) / Chunk.SIZE);
        int size = tileSize * Chunk.SIZE;
        return new Rectangle((getWidth() - size) / 2, BOARD_TOP + (height - size) / 2, size, size);
    }

    private Rectangle hotbarBounds(int slot) {
        int width = SLOTS.length * SLOT_WIDTH + (SLOTS.length - 1) * SLOT_GAP;
        return new Rectangle((getWidth() - width) / 2 + slot * (SLOT_WIDTH + SLOT_GAP),
                getHeight() - HOTBAR_BOTTOM - SLOT_HEIGHT, SLOT_WIDTH, SLOT_HEIGHT);
    }

    private static Point columnAt(Rectangle board, Point point) {
        if (point == null || !board.contains(point)) {
            return null;
        }
        int tileSize = board.width / Chunk.SIZE;
        return new Point((point.x - board.x) / tileSize, (point.y - board.y) / tileSize);
    }

    private void handleClick(MouseEvent event) {
        if (SwingUtilities.isLeftMouseButton(event)) {
            for (int slot = 0; slot < SLOTS.length; slot++) {
                if (hotbarBounds(slot).contains(pointer)) {
                    selected = slot;
                    return;
                }
            }
        }

        Point column = columnAt(boardBounds(), pointer);
        if (column == null) {
            return;
        }
        int top = chunk.surfaceHeight(column.x, column.y);
        if (SwingUtilities.isLeftMouseButton(event) && top < Chunk.SIZE - 1) {
            chunk.setBlock(column.x, top + 1, column.y, SLOTS[selected]);
        } else if (SwingUtilities.isRightMouseButton(event) && top >= 0) {
            chunk.setBlock(column.x, top, column.y, Block.AIR);
        }
    }

    @Override
    protected void paintComponent(Graphics base) {
        super.paintComponent(base);
        Graphics2D graphics = (Graphics2D) base.create();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setFont(HUD_FONT);
            Rectangle board = boardBounds();
            Point column = columnAt(board, pointer);
            paintTerrain(graphics, board, column);
            paintHud(graphics, column);
        } finally {
            graphics.dispose();
        }
    }

    private void paintTerrain(Graphics2D graphics, Rectangle board, Point column) {
        graphics.setColor(EMPTY);
        graphics.fillRect(board.x, board.y, board.width, board.height);
        int tileSize = board.width / Chunk.SIZE;
        for (int z = 0; z < Chunk.SIZE; z++) {
            for (int x = 0; x < Chunk.SIZE; x++) {
                int height = chunk.surfaceHeight(x, z);
                if (height < 0) {
                    continue;
                }
                int left = board.x + x * tileSize;
                int top = board.y + z * tileSize;
                tiles.paint(graphics, chunk.getBlock(x, height, z), left, top, tileSize, flat);
                // Darker low tiles make elevation visible in both display modes.
                graphics.setColor(new Color(0, 0, 0, (Chunk.SIZE - 1 - height) * 8));
                graphics.fillRect(left, top, tileSize, tileSize);
                graphics.setColor(new Color(0, 0, 0, 37));
                graphics.drawRect(left, top, tileSize - 1, tileSize - 1);
            }
        }
        if (column != null) {
            graphics.setColor(ACCENT);
            graphics.drawRect(board.x + column.x * tileSize, board.y + column.y * tileSize,
                    tileSize - 1, tileSize - 1);
        }
    }

    private void paintHud(Graphics2D graphics, Point column) {
        graphics.setColor(TEXT);
        graphics.drawString("Seed " + seed, MARGIN, 24);
        graphics.setColor(MUTED);
        String mode = flat ? "Flat colors" : "Textures";
        graphics.drawString(mode, getWidth() - MARGIN - graphics.getFontMetrics().stringWidth(mode), 24);
        if (column != null) {
            int height = chunk.surfaceHeight(column.x, column.y);
            String cell = "X " + column.x + "   Z " + column.y + "   " + (height < 0 ? "Empty" : "Y " + height);
            graphics.drawString(cell, MARGIN, 45);
        }

        for (int slot = 0; slot < SLOTS.length; slot++) {
            Rectangle box = hotbarBounds(slot);
            graphics.setColor(EMPTY);
            graphics.fillRect(box.x, box.y, box.width, box.height);
            graphics.setColor(slot == selected ? ACCENT : MUTED);
            graphics.drawRect(box.x, box.y, box.width - 1, box.height - 1);
            graphics.drawString(Integer.toString(slot + 1), box.x + 6, box.y + 15);
            tiles.paint(graphics, SLOTS[slot], box.x + 24, box.y + 5, 21, flat);
            String name = SLOTS[slot].name();
            String label = name.charAt(0) + name.substring(1).toLowerCase(Locale.ROOT);
            drawCentered(graphics, label, box.x + box.width / 2, box.y + 41);
        }

        graphics.setColor(MUTED);
        drawCentered(graphics, "Left click place   ·   Right click remove   ·   T textures   ·   N new seed",
                getWidth() / 2, getHeight() - 16);
    }

    private static void drawCentered(Graphics2D graphics, String text, int center, int y) {
        graphics.drawString(text, center - graphics.getFontMetrics().stringWidth(text) / 2, y);
    }
}
