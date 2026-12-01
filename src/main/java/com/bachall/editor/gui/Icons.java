package com.bachall.editor.gui;

import net.minecraft.client.gui.DrawContext;

/** Pixel-art icons drawn with plain fills (no texture files needed), plus the onion logo. */
public final class Icons {
    private static final String[] BOX = {
            "..#####..", ".#.....#.", "#########", "#.......#", "#.......#",
            "#.......#", "#.......#", "#########", "........."};
    private static final String[] FPS = {
            ".........", "......#..", "......#..", "....#.#..", "....#.#.#",
            "..#.#.#.#", "..#.#.#.#", "#.#.#.#.#", "#.#.#.#.#"};
    private static final String[] PIN = {
            "..#####..", ".#######.", ".##...##.", ".##...##.", ".#######.",
            "..#####..", "...###...", "....#....", "....#...."};
    private static final String[] MOUSE = {
            "..#####..", ".###.###.", ".###.###.", ".###.###.", ".#######.",
            ".#######.", ".#######.", ".#######.", "..#####.."};
    private static final String[] KEYS = {
            "...###...", "...#.#...", "...###...", "###.###.#", "#.#.#.#.#",
            "###.###.#", ".........", "#########", "#########"};
    private static final String[] CLOCK = {
            "..#####..", ".#.....#.", "#...#...#", "#...#...#", "#...###.#",
            "#.......#", ".#.....#.", "..#####..", "........."};
    private static final String[] COMPASS = {
            "....#....", "...###...", "..#.#.#..", ".#..#..#.", "#########",
            ".#..#..#.", "..#.#.#..", "...###...", "....#...."};
    private static final String[] SPEED = {
            "..#####..", ".#.....#.", "#...#...#", "#..#....#", "#.#.....#",
            "#.......#", "#########", ".........", "........."};

    private static final String[] ONION = {
            ".....g.g.....",
            "......gg.....",
            "......g......",
            ".....ppp.....",
            "....plppp....",
            "...pllpppp...",
            "..plllpppdp..",
            ".pllllppppdp.",
            ".plllpppppdp.",
            ".pllpppppddp.",
            "..pppppppdp..",
            "...ppppddp...",
            ".....ddd.....",
            "....w.w.w...."};

    private static String[] glyph(String name) {
        return switch (name) {
            case "fps" -> FPS;
            case "pin" -> PIN;
            case "mouse" -> MOUSE;
            case "keys" -> KEYS;
            case "clock" -> CLOCK;
            case "compass" -> COMPASS;
            case "speed" -> SPEED;
            default -> BOX;
        };
    }

    /** Single-color icon, 9x9 cells of size s. */
    public static void draw(DrawContext ctx, String name, int x, int y, int s, int color) {
        String[] g = glyph(name);
        for (int r = 0; r < g.length; r++) {
            for (int c = 0; c < g[r].length(); c++) {
                if (g[r].charAt(c) == '#') ctx.fill(x + c * s, y + r * s, x + c * s + s, y + r * s + s, color);
            }
        }
    }

    /** The Bachall onion: 13x14 cells of size s. */
    public static void onion(DrawContext ctx, int x, int y, int s, float fade) {
        for (int r = 0; r < ONION.length; r++) {
            for (int c = 0; c < ONION[r].length(); c++) {
                int color = onionColor(ONION[r].charAt(c));
                if (color == 0) continue;
                ctx.fill(x + c * s, y + r * s, x + c * s + s, y + r * s + s, Draw.fade(color, fade));
            }
        }
    }

    private static int onionColor(char c) {
        return switch (c) {
            case 'g' -> 0xFF5CCB5F;
            case 'p' -> 0xFFB57EDC;
            case 'l' -> 0xFFE9D3FF;
            case 'd' -> 0xFF8452B3;
            case 'w' -> 0xFFEDE6D8;
            default -> 0;
        };
    }

    private Icons() {}
}
