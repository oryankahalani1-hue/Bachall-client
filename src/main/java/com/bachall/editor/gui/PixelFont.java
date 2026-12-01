package com.bachall.editor.gui;

import com.bachall.editor.Theme;
import net.minecraft.client.gui.DrawContext;

import java.util.Map;

/** Tiny 5x7 pixel font (only the letters needed for the logo), drawn with chroma/accent colors. */
public final class PixelFont {
    private static final Map<Character, String[]> GLYPHS = Map.of(
            'B', new String[]{"####.", "#...#", "#...#", "####.", "#...#", "#...#", "####."},
            'A', new String[]{".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"},
            'C', new String[]{".###.", "#...#", "#....", "#....", "#....", "#...#", ".###."},
            'H', new String[]{"#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"},
            'L', new String[]{"#....", "#....", "#....", "#....", "#....", "#....", "#####"},
            'I', new String[]{"#####", "..#..", "..#..", "..#..", "..#..", "..#..", "#####"},
            'E', new String[]{"#####", "#....", "#....", "####.", "#....", "#....", "#####"},
            'N', new String[]{"#...#", "##..#", "##..#", "#.#.#", "#..##", "#..##", "#...#"},
            'T', new String[]{"#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#.."}
    );

    /** Draws the text and returns its width in pixels. Unknown characters become a gap. */
    public static int draw(DrawContext ctx, String s, int x, int y, int scale, float fade) {
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            String[] g = GLYPHS.get(s.charAt(i));
            if (g == null) {
                cx += 4 * scale;
                continue;
            }
            int color = Draw.fade(Theme.accent(i * 0.06f), fade);
            for (int r = 0; r < g.length; r++) {
                for (int col = 0; col < g[r].length(); col++) {
                    if (g[r].charAt(col) == '#') {
                        ctx.fill(cx + col * scale, y + r * scale, cx + col * scale + scale, y + r * scale + scale, color);
                    }
                }
            }
            cx += 6 * scale;
        }
        return cx - x;
    }

    private PixelFont() {}
}
