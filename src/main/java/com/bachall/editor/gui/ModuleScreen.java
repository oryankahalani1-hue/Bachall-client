package com.bachall.editor.gui;

import com.bachall.editor.BachallEditorMod;
import com.bachall.editor.Theme;
import com.bachall.editor.module.Category;
import com.bachall.editor.module.Module;
import com.bachall.editor.module.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Bachall Client menu: tabs (Mods / Settings / Profiles), a filter sidebar, a search bar and a grid of
 * module cards. Click a card's switch to toggle the module, click the card itself to open its settings.
 * Drawn immediate-mode; clicks come from polling the mouse each frame, like the other Bachall screens.
 */
public class ModuleScreen extends Screen {
    private enum Tab {
        MODS("Mods", 60), SETTINGS("Settings", 72), PROFILES("Profiles", 72);

        final String label;
        final int w;

        Tab(String label, int w) {
            this.label = label;
            this.w = w;
        }
    }

    private static final int CARD_W = 80, CARD_H = 62, GAP = 8;
    private static final int BG = 0xF0121218, ROW_BG = 0xFF1B1B23, CARD = 0xFF20202A, CARD_HI = 0xFF2B2B38;
    private static final int DIM = 0xFF8A8A98, TEXT = 0xFFE6E6EE, OFF = 0xFF3A3A48, DARK = 0xFF101018;
    private static final int OPEN_MS = 320, CLOSE_MS = 200;

    private final Screen parent;
    private TextFieldWidget search;
    private String query = "";

    private Tab tab = Tab.MODS;
    private int filterIdx = 0;
    private Module openModule = null;
    private int scroll = 0;
    private boolean draggingScroll = false;
    private Setting.Slider draggingSlider = null;

    private final Map<String, Float> anims = new HashMap<>();
    private final long opened = System.currentTimeMillis();
    private long closeStart = -1;
    private long lastNanos = System.nanoTime();
    private boolean wasDown = true; // ignore a click that was already held when the screen opened

    // Per-frame state
    private float fa = 1f;
    private int mx, my;
    private boolean mouseDown, clickPending;

    public ModuleScreen(Screen parent) {
        super(Text.literal("Bachall Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        wasDown = true; // swallow the click that brought us here
        search = new TextFieldWidget(textRenderer, 0, 0, 120, 12, Text.literal("Search"));
        search.setDrawsBackground(false);
        search.setMaxLength(32);
        search.setPlaceholder(Text.literal("Search..."));
        search.setText(query);
        search.setChangedListener(s -> {
            query = s;
            scroll = 0;
        });
        addSelectableChild(search);
        setInitialFocus(search);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float raw = closeStart < 0
                ? Math.min(1f, (now - opened) / (float) OPEN_MS)
                : 1f - Math.min(1f, (now - closeStart) / (float) CLOSE_MS);
        if (closeStart >= 0 && raw <= 0f) {
            client.setScreen(parent);
            return;
        }
        float e = Draw.ease(raw);
        fa = e;
        boolean interactive = closeStart < 0 && raw >= 1f;

        long nn = System.nanoTime();
        float dt = Math.min(0.1f, (nn - lastNanos) / 1e9f);
        lastNanos = nn;
        float k = 1f - (float) Math.exp(-dt * 16f); // frame-rate independent smoothing

        mx = mouseX;
        my = mouseY;
        boolean down = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        clickPending = down && !wasDown && interactive;
        if (!down && wasDown) {
            if (draggingSlider != null) BachallEditorMod.MODULES.save();
            draggingSlider = null;
            draggingScroll = false;
        }
        mouseDown = down;
        wasDown = down;

        ctx.fill(0, 0, width, height, ((int) (e * 0x90)) << 24);

        // Window
        int pw = Math.min(width - 16, 540), ph = Math.min(height - 16, 310);
        int px = (width - pw) / 2;
        int py = (height - ph) / 2 + Math.round((1f - e) * 14f);
        Draw.shadow(ctx, px, py, pw, ph, 10, e);
        rr(ctx, px, py, pw, ph, 10, BG);
        int segs = 12, segW = (pw - 24) / segs;
        for (int i = 0; i < segs; i++) rr(ctx, px + 12 + i * segW, py + 1, segW, 2, 0, Theme.accent(i / (float) segs));

        // Logo + title
        Icons.onion(ctx, px + 12, py + 7, 2, fa);
        PixelFont.draw(ctx, "BACHALL CLIENT", px + 46, py + 14, 2, fa);

        // Close button
        int cbx = px + pw - 30, cby = py + 10;
        boolean overX = interactive && in(mx, my, cbx, cby, 20, 20);
        rr(ctx, cbx, cby, 20, 20, 6, overX ? 0xFFE04A4A : ROW_BG);
        ctxt(ctx, "X", cbx + 10, cby + 6, TEXT);
        if (click(cbx, cby, 20, 20)) close();

        // Tabs
        int ty = py + 44, tx = px + 12;
        for (Tab t : Tab.values()) {
            boolean over = interactive && in(mx, my, tx, ty, t.w, 20);
            float a = anim("tab:" + t.name(), t == tab ? 1f : 0f, k);
            rr(ctx, tx, ty, t.w, 20, 6, Theme.blend(over ? CARD_HI : ROW_BG, Theme.accent(0.12f * t.ordinal()), a));
            ctxt(ctx, t.label, tx + t.w / 2, ty + 6, Theme.blend(TEXT, DARK, a));
            if (click(tx, ty, t.w, 20)) {
                tab = t;
                openModule = null;
                scroll = 0;
            }
            tx += t.w + 6;
        }

        // Search bar (Mods tab)
        if (tab == Tab.MODS) {
            int sw = Math.min(160, pw - 12 - tx - 12), sx = px + pw - 12 - sw;
            if (sw > 40) {
                if (search.isFocused()) rr(ctx, sx - 1, ty - 1, sw + 2, 22, 7, Draw.fade(Theme.accent(0.3f), 0.6f));
                rr(ctx, sx, ty, sw, 20, 6, ROW_BG);
                search.setX(sx + 8);
                search.setY(ty + 6);
                search.setWidth(sw - 16);
                search.setAlpha(fa);
                search.render(ctx, mouseX, mouseY, delta);
            }
        }

        // Sidebar
        int sbx = px + 12, sby = py + 74, sbw = 96;
        List<String> filters = new ArrayList<>();
        List<Category> filterCats = new ArrayList<>();
        filters.add("All");
        filterCats.add(null);
        filters.add("Enabled");
        filterCats.add(null);
        for (Category c : Category.values()) {
            for (Module m : BachallEditorMod.MODULES.getModules()) {
                if (m.category() == c) {
                    filters.add(c.label);
                    filterCats.add(c);
                    break;
                }
            }
        }
        if (filterIdx >= filters.size()) filterIdx = 0;

        if (tab == Tab.MODS) {
            ctxt(ctx, "Filter", sbx + sbw / 2, sby + 2, DIM);
            for (int i = 0; i < filters.size(); i++) {
                int fy = sby + 16 + i * 22;
                boolean over = interactive && in(mx, my, sbx, fy, sbw, 18);
                float a = anim("filter:" + i, i == filterIdx ? 1f : 0f, k);
                rr(ctx, sbx, fy, sbw, 18, 6, Theme.blend(over ? CARD_HI : ROW_BG, Theme.accent(0.5f), a));
                ctxt(ctx, filters.get(i), sbx + sbw / 2, fy + 5, Theme.blend(TEXT, DARK, a));
                if (click(sbx, fy, sbw, 18)) {
                    filterIdx = i;
                    openModule = null;
                    scroll = 0;
                }
            }
        }

        int egy = py + ph - 12 - 20;
        boolean overEdit = interactive && in(mx, my, sbx, egy, sbw, 20);
        rr(ctx, sbx, egy, sbw, 20, 6, Theme.blend(ROW_BG, Theme.accent(0.9f), overEdit ? 0.45f : 0.22f));
        ctxt(ctx, "Edit GUI", sbx + sbw / 2, egy + 6, TEXT);
        if (click(sbx, egy, sbw, 20)) {
            client.setScreen(new HudEditorScreen(this));
            return;
        }

        // Main area
        int ax = px + 116, ay = py + 74, aw = pw - 128, ah = ph - 74 - 12;
        switch (tab) {
            case MODS -> {
                if (openModule == null) drawGrid(ctx, ax, ay, aw, ah, k, interactive, filterCats.get(filterIdx));
                else drawModulePage(ctx, ax, ay, aw, k);
            }
            case SETTINGS -> drawGlobalSettings(ctx, ax, ay, aw, k);
            case PROFILES -> drawProfiles(ctx, ax, ay, aw, k);
        }

        if (py + ph + 14 < height) ctxt(ctx, "Esc to close", width / 2, py + ph + 6, DIM);
    }

    // ---- Mods tab: card grid ----------------------------------------------------------------

    private void drawGrid(DrawContext ctx, int ax, int ay, int aw, int ah, float k, boolean interactive, Category cat) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<Module> list = new ArrayList<>();
        for (Module m : BachallEditorMod.MODULES.getModules()) {
            if (filterIdx == 1 && !m.isEnabled()) continue;
            if (filterIdx >= 2 && m.category() != cat) continue;
            if (!q.isEmpty() && !m.getName().toLowerCase(Locale.ROOT).contains(q)) continue;
            list.add(m);
        }

        if (list.isEmpty()) {
            ctxt(ctx, "No modules found", ax + aw / 2, ay + 20, DIM);
            return;
        }

        int gridW = aw - 12;
        int cols = Math.max(1, (gridW + GAP) / (CARD_W + GAP));
        int rows = (list.size() + cols - 1) / cols;
        int contentH = Math.max(0, rows * (CARD_H + GAP) - GAP);
        int maxScroll = Math.max(0, contentH - ah);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        ctx.enableScissor(ax, ay, ax + aw, ay + ah);
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int cx = ax + (i % cols) * (CARD_W + GAP);
            int cy = ay + (i / cols) * (CARD_H + GAP) - scroll;
            if (cy + CARD_H < ay || cy > ay + ah) continue;

            boolean inView = my >= ay && my < ay + ah;
            boolean over = interactive && inView && in(mx, my, cx, cy, CARD_W, CARD_H);
            boolean on = m.isEnabled();
            float hv = anim("c:" + m.getName() + "#h", over ? 1f : 0f, k);
            float kn = anim("c:" + m.getName() + "#k", on ? 1f : 0f, k);
            int accent = Theme.accent(i * 0.07f);

            if (kn > 0.01f) rr(ctx, cx, cy, CARD_W, CARD_H, 7, Draw.fade(accent, kn * 0.75f));
            rr(ctx, cx + 1, cy + 1, CARD_W - 2, CARD_H - 2, 6, Theme.blend(CARD, CARD_HI, hv));

            String name = textRenderer.trimToWidth(m.getName(), CARD_W - 8);
            ctxt(ctx, name, cx + CARD_W / 2, cy + 7, Theme.blend(TEXT, accent, kn));
            Icons.draw(ctx, m.icon(), cx + (CARD_W - 18) / 2, cy + 21, 2, Draw.fade(Theme.blend(0xFFB8B8C8, accent, kn), fa));
            if (hv > 0.05f) {
                for (int d = 0; d < 3; d++) rr(ctx, cx + CARD_W - 14 + d * 3, cy + 6, 2, 2, 0, Draw.fade(DIM, hv));
            }

            int pillX = cx + (CARD_W - 26) / 2, pillY = cy + CARD_H - 18;
            pill(ctx, pillX, pillY, kn, accent);

            if (inView && click(pillX - 6, pillY - 4, 38, 20)) {
                m.toggle();
                BachallEditorMod.MODULES.save();
            } else if (inView && click(cx, cy, CARD_W, CARD_H)) {
                openModule = m;
                scroll = 0;
            }
        }
        ctx.disableScissor();

        if (maxScroll > 0) {
            int tx = ax + aw - 6;
            int thumbH = Math.max(18, ah * ah / contentH);
            int thumbY = ay + Math.round((ah - thumbH) * (scroll / (float) maxScroll));
            rr(ctx, tx, ay, 4, ah, 2, ROW_BG);
            rr(ctx, tx, thumbY, 4, thumbH, 2, Theme.accent(0.4f));
            if (click(tx - 4, ay, 12, ah)) draggingScroll = true;
            if (draggingScroll && mouseDown) {
                float frac = Draw.clamp01((my - ay - thumbH / 2f) / (float) Math.max(1, ah - thumbH));
                scroll = Math.round(frac * maxScroll);
            }
        }
    }

    // ---- Mods tab: one module's settings page ----------------------------------------------

    private void drawModulePage(DrawContext ctx, int ax, int ay, int aw, float k) {
        Module m = openModule;

        boolean overBack = in(mx, my, ax, ay, 58, 20);
        rr(ctx, ax, ay, 58, 20, 6, overBack ? CARD_HI : ROW_BG);
        ctxt(ctx, "< Back", ax + 29, ay + 6, TEXT);
        if (click(ax, ay, 58, 20)) {
            openModule = null;
            return;
        }
        txt(ctx, m.getName(), ax + 68, ay + 6, Theme.accent(0.2f));

        float kn = anim("m:" + m.getName(), m.isEnabled() ? 1f : 0f, k);
        int pillX = ax + aw - 36, pillY = ay + 4;
        txt(ctx, m.isEnabled() ? "On" : "Off", pillX - 8 - textRenderer.getWidth(m.isEnabled() ? "On" : "Off"), ay + 6, DIM);
        pill(ctx, pillX, pillY, kn, Theme.accent(0.2f));
        if (click(pillX - 6, pillY - 4, 38, 20)) {
            m.toggle();
            BachallEditorMod.MODULES.save();
        }

        int y = ay + 30;
        List<Setting> settings = m.settings();
        if (settings.isEmpty()) {
            ctxt(ctx, "This module has no settings", ax + aw / 2, y + 10, DIM);
            return;
        }
        for (Setting s : settings) {
            String key = "s:" + m.getName() + "/" + s.name;
            if (s instanceof Setting.Bool b) {
                y += toggleRow(ctx, key, b.name, b.get(), ax, y, aw, k, () -> {
                    b.toggle();
                    BachallEditorMod.MODULES.save();
                }) + 4;
            } else if (s instanceof Setting.Mode md) {
                y += cycleRow(ctx, key, md.name, md.get(), ax, y, aw, k, () -> {
                    md.next();
                    BachallEditorMod.MODULES.save();
                }) + 4;
            } else if (s instanceof Setting.Slider sl) {
                y += sliderRow(ctx, sl, ax, y, aw) + 4;
            }
        }
    }

    // ---- Settings tab ------------------------------------------------------------------------

    private void drawGlobalSettings(DrawContext ctx, int ax, int ay, int aw, float k) {
        int y = ay;
        y += cycleRow(ctx, "g:theme", "Theme", Theme.mode().label, ax, y, aw, k, () -> {
            Theme.next();
            BachallEditorMod.MODULES.save();
        }) + 4;
        y += toggleRow(ctx, "g:title", "Custom Title Screen", Theme.customTitle(), ax, y, aw, k, () -> {
            Theme.setCustomTitle(!Theme.customTitle());
            BachallEditorMod.MODULES.save();
        }) + 4;
        y += toggleRow(ctx, "g:particles", "Title Particles", Theme.particles(), ax, y, aw, k, () -> {
            Theme.setParticles(!Theme.particles());
            BachallEditorMod.MODULES.save();
        }) + 4;
    }

    // ---- Profiles tab ------------------------------------------------------------------------

    private void drawProfiles(DrawContext ctx, int ax, int ay, int aw, float k) {
        int y = ay;
        for (int slot = 1; slot <= 3; slot++) {
            boolean exists = BachallEditorMod.MODULES.profileExists(slot);
            rr(ctx, ax, y, aw, 30, 6, ROW_BG);
            txt(ctx, "Profile " + slot, ax + 10, y + 5, TEXT);
            txt(ctx, exists ? "Saved" : "Empty", ax + 10, y + 17, DIM);
            int bw = 46;
            if (smallButton(ctx, "p:save" + slot, "Save", ax + aw - 10 - bw * 2 - 6, y + 6, bw, true, k)) {
                BachallEditorMod.MODULES.saveProfile(slot);
            }
            if (smallButton(ctx, "p:load" + slot, "Load", ax + aw - 10 - bw, y + 6, bw, exists, k)) {
                BachallEditorMod.MODULES.loadProfile(slot);
            }
            y += 34;
        }
        txt(ctx, "A profile stores module switches, settings, HUD positions and theme.", ax, y + 6, DIM);
    }

    // ---- Row widgets -------------------------------------------------------------------------

    private int toggleRow(DrawContext ctx, String key, String label, boolean on, int x, int y, int w, float k, Runnable onClick) {
        int h = 22;
        boolean over = in(mx, my, x, y, w, h);
        float hv = anim(key + "#h", over ? 1f : 0f, k);
        float kn = anim(key + "#k", on ? 1f : 0f, k);
        int accent = Theme.accent(y / 300f);
        rr(ctx, x, y, w, h, 6, Theme.blend(ROW_BG, CARD_HI, hv));
        txt(ctx, label, x + 10, y + 7, Theme.blend(TEXT, accent, kn));
        pill(ctx, x + w - 36, y + 5, kn, accent);
        if (click(x, y, w, h)) onClick.run();
        return h;
    }

    private int cycleRow(DrawContext ctx, String key, String label, String value, int x, int y, int w, float k, Runnable onClick) {
        int h = 22;
        boolean over = in(mx, my, x, y, w, h);
        float hv = anim(key + "#h", over ? 1f : 0f, k);
        int accent = Theme.accent(y / 300f);
        rr(ctx, x, y, w, h, 6, Theme.blend(ROW_BG, CARD_HI, hv));
        txt(ctx, label, x + 10, y + 7, TEXT);
        int vw = textRenderer.getWidth(value) + 16;
        rr(ctx, x + w - 8 - vw, y + 3, vw, 16, 5, Draw.fade(accent, 0.25f + 0.2f * hv));
        ctxt(ctx, value, x + w - 8 - vw / 2, y + 7, TEXT);
        if (click(x, y, w, h)) onClick.run();
        return h;
    }

    private int sliderRow(DrawContext ctx, Setting.Slider s, int x, int y, int w) {
        int h = 32;
        int accent = Theme.accent(y / 300f);
        rr(ctx, x, y, w, h, 6, ROW_BG);
        txt(ctx, s.name, x + 10, y + 6, TEXT);
        String v = s.display();
        txt(ctx, v, x + w - 10 - textRenderer.getWidth(v), y + 6, accent);

        int tx = x + 10, tw = w - 20, ty = y + 21;
        if (click(tx - 4, y + 14, tw + 8, 16)) draggingSlider = s;
        if (draggingSlider == s && mouseDown) s.setFraction((mx - tx) / (float) tw);

        int fill = Math.round(tw * s.fraction());
        rr(ctx, tx, ty, tw, 4, 2, OFF);
        rr(ctx, tx, ty, Math.max(4, fill), 4, 2, accent);
        rr(ctx, tx + fill - 4, ty - 2, 8, 8, 4, 0xFFFFFFFF);
        return h;
    }

    private boolean smallButton(DrawContext ctx, String key, String label, int x, int y, int w, boolean enabled, float k) {
        boolean over = enabled && in(mx, my, x, y, w, 18);
        float hv = anim(key, over ? 1f : 0f, k);
        int accent = Theme.accent(0.6f);
        rr(ctx, x, y, w, 18, 6, enabled ? Theme.blend(Theme.blend(ROW_BG, accent, 0.3f), accent, hv * 0.6f) : 0xFF16161C);
        ctxt(ctx, label, x + w / 2, y + 5, enabled ? TEXT : OFF);
        return enabled && click(x, y, w, 18);
    }

    private void pill(DrawContext ctx, int x, int y, float kn, int accent) {
        rr(ctx, x, y, 26, 12, 6, Theme.blend(OFF, accent, kn));
        rr(ctx, x + 2 + Math.round(kn * 14), y + 2, 8, 8, 4, 0xFFFFFFFF);
    }

    // ---- Helpers -----------------------------------------------------------------------------

    private float anim(String key, float target, float k) {
        float v = anims.getOrDefault(key, target);
        v += (target - v) * k;
        anims.put(key, v);
        return v;
    }

    /** Consumes this frame's click if it landed inside the rectangle. */
    private boolean click(int x, int y, int w, int h) {
        if (clickPending && in(mx, my, x, y, w, h)) {
            clickPending = false;
            return true;
        }
        return false;
    }

    private void rr(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        Draw.roundRect(ctx, x, y, w, h, r, Draw.fade(color, fa));
    }

    private void txt(DrawContext ctx, String s, int x, int y, int color) {
        int a = (int) (((color >>> 24) & 0xFF) * fa);
        if (a < 8) return; // very low alpha would render fully opaque
        ctx.drawText(textRenderer, s, x, y, (a << 24) | (color & 0xFFFFFF), false);
    }

    private void ctxt(DrawContext ctx, String s, int cx, int y, int color) {
        txt(ctx, s, cx - textRenderer.getWidth(s) / 2, y, color);
    }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Starts the closing animation; the screen is left once it has finished. */
    @Override
    public void close() {
        if (closeStart < 0) closeStart = System.currentTimeMillis();
    }
}
