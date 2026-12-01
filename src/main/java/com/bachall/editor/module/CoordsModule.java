package com.bachall.editor.module;

import net.minecraft.client.MinecraftClient;

import java.util.Locale;

public class CoordsModule extends TextModule {
    private final Setting.Bool decimals = add(new Setting.Bool("Show Decimals", false));

    public CoordsModule() { super("Coordinates", 4, 22); }

    @Override public String icon() { return "pin"; }

    @Override
    protected String text(MinecraftClient c) {
        var p = c.player;
        if (p == null) return "XYZ: 0 / 0 / 0";
        if (decimals.get()) {
            return String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f", p.getX(), p.getY(), p.getZ());
        }
        return "XYZ: " + p.getBlockX() + " / " + p.getBlockY() + " / " + p.getBlockZ();
    }
}
