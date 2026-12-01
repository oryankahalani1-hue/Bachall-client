package com.bachall.editor.gui;

import com.bachall.editor.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.Map;
import java.util.Random;

/**
 * Styled main menu: gradient background tinted by the theme, drifting particles, a pixel-font
 * animated logo and hover-animated buttons. Drawn and clicked manually like the other Bachall screens.
 */
public class BachallTitleScreen extends Screen {
    private static final String[] LABELS = {"Singleplayer", "Multiplayer", "Options", "Bachall Settings", "Quit Game"};
    private static final int BTN_W = 200, BTN_H = 22, BTN_GAP = 6;

    // 5x7 pixel glyphs for the logo
    private static final Map<Character, String[]> FONT = Map.of(
            'B', new String[]{"####.", "#...#", "#...#", "####.", "#...#", "#...#", "####."},
            'A', new String[]{".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"},
            'C', new String[]{".###.", "#...#", "#....", "#....", "#....", "#...#", ".###."},
            'H', new String[]{"#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"},
            'L', new String[]{"#....", "#....", "#....", "#....", "#....", "#....", "#####"}
    );
    private static final String LOGO = "BACHALL";

    private static final int PARTICLES = 70;

    private final long start = System.currentTimeMillis();
    private final float[] hover = new float[LABELS.length];
    private final float[] pxs = new float[PARTICLES], pys = new float[PARTICLES],
            speed = new float[PARTICLES], phase = new float[PARTICLES];
    private final int[] psize = new int[PARTICLES];
    private boolean wasDown = true;

    public BachallTitleScreen() {
        super(Text.literal("Bachall Client"));
        Random r = new Random(7);
        for (int i = 0; i < PARTICLES; i++) {
            pxs[i] = r.nextFloat();
            pys[i] = r.nextFloat();
            speed[i] = 0.01f + r.nextFloat() * 0.03f;
            phase[i] = r.nextFloat() * 6.28f;
            psize[i] = 1 + r.nextInt(2);
        }
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float t = (now - start) / 1000f;

        // Background
        int accent = Theme.accent(0f);
        ctx.fillGradient(0, 0, width, height, 0xFF06060C, Theme.blend(0xFF0B0B14, accent, 0.22f));

        if (Theme.particles()) {
            for (int i = 0; i < PARTICLES; i++) {
                float py = ((pys[i] - t * speed[i]) % 1f + 1f) % 1f;
                float px = pxs[i] + (float) Math.sin(t * 0.5f + phase[i]) * 0.01f;
                int alpha = 0x30 + (int) (0x50 * (0.5 + 0.5 * Math.sin(t * 2 + phase[i])));
                int sx = (int) (px * width), sy = (int) (py * height);
                ctx.fill(sx, sy, sx + psize[i], sy + psize[i], Theme.alpha(Theme.accent(px), alpha));
            }
        }
        for (int i = 0; i < width; i += 4) {
            ctx.fill(i, height - 3, Math.min(i + 4, width), height, Theme.accent(i / (float) width));
        }

        // Layout
        int s = Math.max(2, Math.min(5, (width - 40) / 42));
        int logoH = 7 * s;
        int contentH = logoH + 8 + 10 + 22 + LABELS.length * (BTN_H + BTN_GAP);
        int top = Math.max(8, (height - contentH) / 2);

        // Logo
        int logoW = LOGO.length() * 6 * s - s;
        int lx = (width - logoW) / 2;
        for (int i = 0; i < LOGO.length(); i++) {
            String[] g = FONT.get(LOGO.charAt(i));
            int gx = lx + i * 6 * s;
            int gy = top + (int) (Math.sin(t * 2f + i * 0.6f) * 2);
            glyph(ctx, g, gx + s / 2 + 1, gy + s / 2 + 1, s, Theme.alpha(Theme.accent(i * 0.08f), 0x50));
            glyph(ctx, g, gx, gy, s, Theme.accent(i * 0.08f));
        }

        // Subtitle
        String sub = "C L I E N T";
        int sx = (width - textRenderer.getWidth(sub)) / 2;
        for (int i = 0; i < sub.length(); i++) {
            String ch = String.valueOf(sub.charAt(i));
            ctx.drawText(textRenderer, ch, sx, top + logoH + 10, Theme.accent(0.4f + i * 0.04f), true);
            sx += textRenderer.getWidth(ch);
        }

        // Buttons
        boolean down = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean clicked = down && !wasDown;
        wasDown = down;

        int bx = (width - BTN_W) / 2;
        int by = top + logoH + 8 + 10 + 22;
        for (int i = 0; i < LABELS.length; i++) {
            boolean over = mouseX >= bx && mouseX < bx + BTN_W && mouseY >= by && mouseY < by + BTN_H;
            hover[i] += ((over ? 1f : 0f) - hover[i]) * 0.25f;
            float h = hover[i];
            int a = Theme.accent(i * 0.12f);

            ctx.fill(bx, by, bx + BTN_W, by + BTN_H, Theme.blend(0xA010101A, Theme.alpha(a, 0x60), h));
            ctx.fill(bx, by, bx + 2 + (int) (h * 8), by + BTN_H, a);        // accent bar grows on hover
            edge(ctx, bx, by, BTN_W, BTN_H, Theme.alpha(a, (int) (0x40 + 0x80 * h)));

            int tx = bx + (BTN_W - textRenderer.getWidth(LABELS[i])) / 2;
            ctx.drawText(textRenderer, LABELS[i], tx, by + (BTN_H - 8) / 2, 0xFFFFFFFF, true);

            if (clicked && over) {
                activate(i);
                return;
            }
            by += BTN_H + BTN_GAP;
        }

        ctx.drawText(textRenderer, "Bachall Client 1.0.0", 4, height - 14, 0xFF8A8A98, true);
        String mc = "Minecraft 1.21.11";
        ctx.drawText(textRenderer, mc, width - textRenderer.getWidth(mc) - 4, height - 14, 0xFF8A8A98, true);

        // Fade in from black
        float f = Math.min(1f, t / 0.4f);
        if (f < 1f) ctx.fill(0, 0, width, height, (int) ((1f - f) * 255) << 24);
    }

    private void activate(int i) {
        switch (i) {
            case 0 -> client.setScreen(new SelectWorldScreen(this));
            case 1 -> client.setScreen(new MultiplayerScreen(this));
            case 2 -> client.setScreen(new OptionsScreen(this, client.options));
            case 3 -> client.setScreen(new ModuleScreen(this));
            default -> client.scheduleStop();
        }
    }

    private static void glyph(DrawContext ctx, String[] g, int x, int y, int s, int color) {
        for (int r = 0; r < g.length; r++) {
            for (int c = 0; c < g[r].length(); c++) {
                if (g[r].charAt(c) == '#') ctx.fill(x + c * s, y + r * s, x + c * s + s, y + r * s + s, color);
            }
        }
    }

    private static void edge(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }
}
