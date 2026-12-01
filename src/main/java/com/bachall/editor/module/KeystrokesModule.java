package com.bachall.editor.module;

import com.bachall.editor.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;

public class KeystrokesModule extends Module {
    private static final int SIZE = 20, GAP = 2, TOTAL = SIZE * 3 + GAP * 2;
    private static final int BG = 0x9010101A;

    /** Per-key fade amount (0 = released, 1 = pressed) so keys light up and fade out smoothly. */
    private final float[] fade = new float[5];
    private final Setting.Bool spacebar = add(new Setting.Bool("Show Spacebar", true));

    public KeystrokesModule() { super("Keystrokes", true, 0, 0); }

    @Override public String icon() { return "keys"; }

    @Override
    protected int[] defaultPosition(MinecraftClient c) {
        return new int[]{c.getWindow().getScaledWidth() - TOTAL - 6, c.getWindow().getScaledHeight() - TOTAL - 6};
    }

    @Override public int width(MinecraftClient c) { return TOTAL; }
    @Override public int height(MinecraftClient c) { return spacebar.get() ? TOTAL : SIZE * 2 + GAP; }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, int x, int y) {
        var o = client.options;
        key(ctx, client, o.forwardKey, "W", x + SIZE + GAP, y, SIZE, 0);
        key(ctx, client, o.leftKey, "A", x, y + SIZE + GAP, SIZE, 1);
        key(ctx, client, o.backKey, "S", x + SIZE + GAP, y + SIZE + GAP, SIZE, 2);
        key(ctx, client, o.rightKey, "D", x + 2 * (SIZE + GAP), y + SIZE + GAP, SIZE, 3);
        if (spacebar.get()) key(ctx, client, o.jumpKey, "", x, y + 2 * (SIZE + GAP), TOTAL, 4);
    }

    private void key(DrawContext ctx, MinecraftClient client, KeyBinding kb, String label, int x, int y, int w, int i) {
        fade[i] += ((kb.isPressed() ? 1f : 0f) - fade[i]) * 0.35f;
        float f = fade[i];
        int accent = Theme.accent((x + y) / 300f);

        ctx.fill(x, y, x + w, y + SIZE, Theme.blend(BG, Theme.alpha(accent, 0xD0), f));
        int edge = Theme.alpha(accent, (int) (0x50 + 0x80 * f));
        ctx.fill(x, y, x + w, y + 1, edge);
        ctx.fill(x, y + SIZE - 1, x + w, y + SIZE, edge);
        ctx.fill(x, y, x + 1, y + SIZE, edge);
        ctx.fill(x + w - 1, y, x + w, y + SIZE, edge);

        int fg = Theme.blend(0xFFFFFFFF, 0xFF101018, f);
        if (label.isEmpty()) {
            ctx.fill(x + 6, y + SIZE / 2, x + w - 6, y + SIZE / 2 + 1, fg);
        } else {
            int tw = client.textRenderer.getWidth(label);
            ctx.drawText(client.textRenderer, label, x + (w - tw) / 2, y + 6, fg, false);
        }
    }
}
