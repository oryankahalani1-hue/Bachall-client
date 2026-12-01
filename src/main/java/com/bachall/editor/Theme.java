package com.bachall.editor;

/** Shared colors for the HUD and menus: an animated chroma mode or a fixed accent color. */
public final class Theme {
    public enum Mode {
        CHROMA("Chroma", -1),
        CYAN("Cyan", 0x00E5FF),
        PURPLE("Purple", 0xB26BFF),
        PINK("Pink", 0xFF5CC8),
        RED("Red", 0xFF4D4D),
        GREEN("Green", 0x3DFF8A);

        public final String label;
        final int rgb;

        Mode(String label, int rgb) {
            this.label = label;
            this.rgb = rgb;
        }
    }

    private static Mode mode = Mode.CHROMA;

    public static Mode mode() { return mode; }
    public static void setMode(Mode m) { mode = m; }

    public static void next() {
        Mode[] all = Mode.values();
        mode = all[(mode.ordinal() + 1) % all.length];
    }

    /** Opaque accent color. In chroma mode, offset shifts the hue so nearby elements form a gradient. */
    public static int accent(float offset) {
        if (mode != Mode.CHROMA) return 0xFF000000 | mode.rgb;
        float h = (System.currentTimeMillis() % 5000L) / 5000f + offset;
        return 0xFF000000 | hsv(h, 0.65f, 1f);
    }

    public static int alpha(int argb, int a) { return (a << 24) | (argb & 0xFFFFFF); }

    public static int blend(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a = (int) (((c1 >>> 24) & 0xFF) * (1 - t) + ((c2 >>> 24) & 0xFF) * t);
        int r = (int) (((c1 >> 16) & 0xFF) * (1 - t) + ((c2 >> 16) & 0xFF) * t);
        int g = (int) (((c1 >> 8) & 0xFF) * (1 - t) + ((c2 >> 8) & 0xFF) * t);
        int b = (int) ((c1 & 0xFF) * (1 - t) + (c2 & 0xFF) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int hsv(float h, float s, float v) {
        h = h - (float) Math.floor(h);
        int i = (int) (h * 6);
        float f = h * 6 - i;
        float p = v * (1 - s), q = v * (1 - f * s), t = v * (1 - (1 - f) * s);
        float r, g, b;
        switch (i % 6) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    private static boolean customTitle = true;
    private static boolean particles = true;

    public static boolean customTitle() { return customTitle; }
    public static void setCustomTitle(boolean v) { customTitle = v; }
    public static boolean particles() { return particles; }
    public static void setParticles(boolean v) { particles = v; }

    private Theme() {}
}
