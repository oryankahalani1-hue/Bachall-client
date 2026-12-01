package com.bachall.editor.gui;

import net.minecraft.client.gui.DrawContext;

/** Small drawing helpers: anti-aliased rounded rectangles (and circles/pills) plus easing and alpha utilities. */
public final class Draw {
    public static float clamp01(float v) { return Math.max(0f, Math.min(1f, v)); }

    /** Ease-out cubic: fast start, soft landing. */
    public static float ease(float t) {
        float u = 1f - clamp01(t);
        return 1f - u * u * u;
    }

    /** Multiplies the alpha channel of an ARGB color by f (0..1). */
    public static int fade(int argb, float f) {
        int a = (int) (((argb >>> 24) & 0xFF) * clamp01(f));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    /**
     * Filled rounded rectangle. Corners are drawn row by row with one partially transparent edge pixel
     * for smoothing. When r is half of the width/height the result is a pill or a circle.
     */
    public static void roundRect(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        int a = color >>> 24;
        if (a == 0 || w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        int rgb = color & 0xFFFFFF;
        ctx.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            double xe = r - Math.sqrt(Math.max(0.0, (double) r * r - dy * dy));
            int full = (int) Math.ceil(xe);
            int top = y + i, bottom = y + h - 1 - i;
            ctx.fill(x + full, top, x + w - full, top + 1, color);
            ctx.fill(x + full, bottom, x + w - full, bottom + 1, color);
            if (full > xe) {
                int ea = (int) (a * (full - xe));
                if (ea > 0) {
                    int ec = (ea << 24) | rgb;
                    int edge = full - 1;
                    ctx.fill(x + edge, top, x + edge + 1, top + 1, ec);
                    ctx.fill(x + w - edge - 1, top, x + w - edge, top + 1, ec);
                    ctx.fill(x + edge, bottom, x + edge + 1, bottom + 1, ec);
                    ctx.fill(x + w - edge - 1, bottom, x + w - edge, bottom + 1, ec);
                }
            }
        }
    }

    /** Soft shadow made of a few expanding, very transparent rounded rects. */
    public static void shadow(DrawContext ctx, int x, int y, int w, int h, int r, float strength) {
        for (int k = 1; k <= 4; k++) {
            int a = (int) (0x14 * strength);
            roundRect(ctx, x - k, y - k + 2, w + 2 * k, h + 2 * k, r + k, a << 24);
        }
    }

    private Draw() {}
}
