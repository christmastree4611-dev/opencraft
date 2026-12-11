package org.opencraft.client;

import java.awt.AWTException;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.io.Serial;
import java.util.BitSet;
import java.util.Locale;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import org.opencraft.block.Block;
import org.opencraft.world.Chunk;
import org.opencraft.world.TerrainGenerator;
import org.opencraft.world.World;

public final class TerrainPreview extends JPanel {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Block[] SLOTS = {Block.MOSS, Block.SOIL, Block.STONE, Block.LOG, Block.LEAVES};
    private static final Color PANEL = new Color(29, 39, 37, 224);
    private static final Color CREAM = new Color(251, 241, 214);
    private static final Color GOLD = new Color(245, 196, 109);
    private static final Font HUD = new Font(Font.MONOSPACED, Font.PLAIN, 12);
    private static final int SLOT = 48;
    private static final int GAP = 3;
    private final VoxelRenderer renderer = new VoxelRenderer();
    private final VoxelRay target = new VoxelRay();
    private final Player player = new Player();
    private final BitSet keys = new BitSet();
    private final Timer timer = new Timer(16, e -> update());
    private World world;
    private long seed;
    private boolean flat, active;
    private int selected;
    private long lastTick;
    private Robot mouseRobot;
    private Point lastMouse;

    TerrainPreview(long seed, boolean flat) {
        this.flat = flat;
        setFocusable(true);
        setPreferredSize(new Dimension(960, 600));
        regenerate(seed);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                int key = event.getKeyCode();
                if (!keys.get(key)) {
                    keys.set(key);
                    handleKey(key);
                }
            }

            @Override
            public void keyReleased(KeyEvent event) {
                keys.clear(event.getKeyCode());
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) {
                releaseMouse();
            }
        });
        var mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                requestFocusInWindow();
                if (!active) {
                    if (SwingUtilities.isLeftMouseButton(event)) {
                        for (int i = 0; i < SLOTS.length; i++) {
                            if (slotBounds(i).contains(event.getPoint())) {
                                selected = i;
                                repaint();
                                return;
                            }
                        }
                        enterWorld(event.getPoint());
                    }
                } else if (SwingUtilities.isLeftMouseButton(event) || SwingUtilities.isRightMouseButton(event)) {
                    edit(SwingUtilities.isLeftMouseButton(event));
                }
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                lookAt(event.getPoint());
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                lookAt(event.getPoint());
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent event) {
                selected = Math.floorMod(selected + event.getWheelRotation(), SLOTS.length);
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
    }

    public static void open(long seed, boolean flat) {
        SwingUtilities.invokeLater(() -> {
            var window = new JFrame("OpenCraft");
            var preview = new TerrainPreview(seed, flat);
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setContentPane(preview);
            window.setMinimumSize(new Dimension(520, 410));
            window.pack();
            window.setLocationByPlatform(true);
            window.setVisible(true);
            preview.requestFocusInWindow();
        });
    }

    private void regenerate(long seed) {
        this.seed = seed;
        world = new World(seed);
        player.spawn(world);
        repaint();
    }

    private void handleKey(int key) {
        if (key >= KeyEvent.VK_1 && key < KeyEvent.VK_1 + SLOTS.length) {
            selected = key - KeyEvent.VK_1;
        } else {
            switch (key) {
                case KeyEvent.VK_T -> flat = !flat;
                case KeyEvent.VK_N -> regenerate(TerrainGenerator.randomSeed());
                case KeyEvent.VK_ESCAPE -> releaseMouse();
                case KeyEvent.VK_ENTER -> {
                    if (!active) {
                        enterWorld(getMousePosition());
                    }
                }
                default -> { return; }
            }
        }
        repaint();
    }

    private void enterWorld(Point pointer) {
        active = true;
        lastMouse = pointer;
        try {
            mouseRobot = new Robot(getGraphicsConfiguration().getDevice());
            var transparent = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            setCursor(Toolkit.getDefaultToolkit().createCustomCursor(transparent, new Point(), "Look"));
            centerMouse();
        } catch (AWTException | SecurityException ex) {
            // Arrow-key look still works on desktops that restrict pointer warping.
            mouseRobot = null;
        }
        lastTick = System.nanoTime();
        timer.start();
        repaint();
    }

    private void releaseMouse() {
        active = false;
        timer.stop();
        keys.clear();
        mouseRobot = null;
        setCursor(Cursor.getDefaultCursor());
        repaint();
    }

    private void centerMouse() {
        Point center = new Point(getWidth() / 2, getHeight() / 2);
        SwingUtilities.convertPointToScreen(center, this);
        mouseRobot.mouseMove(center.x, center.y);
    }

    private boolean readMouse() {
        if (mouseRobot == null) {
            return false;
        }
        var pointer = MouseInfo.getPointerInfo();
        if (pointer == null) {
            return false;
        }
        Point local = pointer.getLocation();
        SwingUtilities.convertPointFromScreen(local, this);
        int dx = local.x - getWidth() / 2, dy = local.y - getHeight() / 2;
        if (dx == 0 && dy == 0) {
            return false;
        }
        player.look(dx * 0.003, -dy * 0.003);
        centerMouse();
        return true;
    }

    private void lookAt(Point current) {
        if (active && mouseRobot == null) {
            if (lastMouse != null) {
                player.look((current.x - lastMouse.x) * 0.003, (lastMouse.y - current.y) * 0.003);
                repaint();
            }
            lastMouse = current;
        }
    }

    private int axis(int positive, int negative) {
        return (keys.get(positive) ? 1 : 0) - (keys.get(negative) ? 1 : 0);
    }

    private void update() {
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - lastTick) * 1e-9);
        lastTick = now;
        int turn = axis(KeyEvent.VK_RIGHT, KeyEvent.VK_LEFT);
        int tilt = axis(KeyEvent.VK_UP, KeyEvent.VK_DOWN);
        player.look(turn * 1.8 * dt, tilt * 1.8 * dt);
        boolean turned = readMouse();
        double x = player.x, y = player.y, z = player.z;
        int forward = axis(KeyEvent.VK_W, KeyEvent.VK_S);
        int right = axis(KeyEvent.VK_D, KeyEvent.VK_A);
        // Short physics steps prevent crossing a block between collision checks.
        int steps = Math.max(1, (int) Math.ceil(dt * 120));
        for (int i = 0; i < steps; i++) {
            player.move(world, dt / steps, forward, right, keys.get(KeyEvent.VK_SPACE));
        }
        if (turned || turn != 0 || tilt != 0 || player.x != x || player.y != y || player.z != z) {
            repaint();
        }
    }

    private void edit(boolean place) {
        double cp = Math.cos(player.pitch);
        if (target.cast(world, player.x, player.y + Player.EYE, player.z, Math.sin(player.yaw) * cp,
                Math.sin(player.pitch), Math.cos(player.yaw) * cp, VoxelRenderer.REACH)) {
            if (place) {
                int x = target.x + target.nx, y = target.y + target.ny, z = target.z + target.nz;
                if (y >= 0 && y < Chunk.SIZE && !player.overlaps(x, y, z)
                        && world.getBlock(x, y, z) == Block.AIR) {
                    world.setBlock(x, y, z, SLOTS[selected]);
                }
            } else {
                world.setBlock(target.x, target.y, target.z, Block.AIR);
            }
            repaint();
        }
    }

    private Rectangle slotBounds(int slot) {
        int left = (getWidth() - (SLOTS.length * (SLOT + GAP) - GAP)) / 2;
        return new Rectangle(left + slot * (SLOT + GAP), getHeight() - SLOT - 14, SLOT, SLOT);
    }

    @Override
    protected void paintComponent(Graphics base) {
        super.paintComponent(base);
        Graphics2D g = (Graphics2D) base.create();
        try {
            double scale = Math.min(1, Math.min(480.0 / getWidth(), 300.0 / getHeight()));
            int w = Math.max(1, (int) Math.round(getWidth() * scale));
            int h = Math.max(1, (int) Math.round(getHeight() * scale));
            var frame = renderer.render(world, player, w, h, flat);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(frame, 0, 0, getWidth(), getHeight(), null);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(HUD);
            paintHud(g);
        } finally {
            g.dispose();
        }
    }

    private void paintHud(Graphics2D g) {
        String position = "X " + (int) Math.floor(player.x) + "   Y " + (int) Math.floor(player.y)
                + "   Z " + (int) Math.floor(player.z);
        label(g, "Seed " + seed, 14, 14);
        label(g, position, 14, 41);
        String status = active ? "Esc  Release mouse" : (flat ? "Flat colors" : "Textures") + "  [T]";
        label(g, status, getWidth() - g.getFontMetrics().stringWidth(status) - 32, 14);

        int cx = getWidth() / 2, cy = getHeight() / 2;
        g.setColor(PANEL);
        g.fillRect(cx - 6, cy - 1, 13, 3);
        g.fillRect(cx - 1, cy - 6, 3, 13);
        g.setColor(Color.WHITE);
        g.drawLine(cx - 5, cy, cx + 5, cy);
        g.drawLine(cx, cy - 5, cx, cy + 5);

        int barY = slotBounds(0).y;
        if (active) {
            centeredLabel(g, title(SLOTS[selected]), barY - 31);
        } else {
            centeredLabel(g, "Click to explore", barY - 89);
            centeredLabel(g, "WASD move   Space jump   Mouse / arrows look", barY - 60);
            centeredLabel(g, "Left click place   Right click remove   N new seed", barY - 34);
        }
        for (int i = 0; i < SLOTS.length; i++) {
            Rectangle box = slotBounds(i);
            g.setColor(PANEL);
            g.fillRect(box.x, box.y, box.width, box.height);
            g.setColor(i == selected ? GOLD : new Color(173, 185, 161));
            g.drawRect(box.x, box.y, box.width - 1, box.height - 1);
            if (i == selected) {
                g.drawRect(box.x + 1, box.y + 1, box.width - 3, box.height - 3);
            }
            BlockTiles.paint(g, SLOTS[i], box.x + 14, box.y + 13, 25, flat);
            g.setColor(CREAM);
            g.drawString(Integer.toString(i + 1), box.x + 5, box.y + 13);
        }
    }

    private static String title(Block block) {
        String s = block.name().toLowerCase(Locale.ROOT);
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private void centeredLabel(Graphics2D g, String text, int y) {
        label(g, text, (getWidth() - g.getFontMetrics().stringWidth(text) - 18) / 2, y);
    }

    private static void label(Graphics2D g, String text, int x, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.setColor(PANEL);
        g.fillRect(x, y, fm.stringWidth(text) + 18, 24);
        g.setColor(CREAM);
        g.drawString(text, x + 9, y + 16);
    }
}
