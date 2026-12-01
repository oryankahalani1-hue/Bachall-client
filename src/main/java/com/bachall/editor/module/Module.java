package com.bachall.editor.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public static final int UNSET = Integer.MIN_VALUE;

    private final String name;
    private boolean enabled;
    private final int defX, defY;
    private final List<Setting> settings = new ArrayList<>();
    public int x = UNSET, y = UNSET;

    protected Module(String name, boolean enabledByDefault, int defX, int defY) {
        this.name = name;
        this.enabled = enabledByDefault;
        this.defX = defX;
        this.defY = defY;
    }

    public String getName() { return name; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean e) { enabled = e; }
    public void toggle() { enabled = !enabled; }

    /** Menu filter this module is listed under. */
    public Category category() { return Category.HUD; }

    /** Icon name shown on the module's card (see gui/Icons). */
    public String icon() { return "box"; }

    /** Options shown on this module's settings page. */
    public List<Setting> settings() { return settings; }

    protected <T extends Setting> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    /** Default position; override for layouts that depend on the window size. */
    protected int[] defaultPosition(MinecraftClient client) { return new int[]{defX, defY}; }

    public void resetPosition(MinecraftClient client) {
        int[] p = defaultPosition(client);
        x = p[0];
        y = p[1];
    }

    public abstract int width(MinecraftClient client);
    public abstract int height(MinecraftClient client);

    public void tick(MinecraftClient client) {}

    /** Draw with the top-left corner at (x, y). */
    public abstract void render(DrawContext context, MinecraftClient client, int x, int y);
}
