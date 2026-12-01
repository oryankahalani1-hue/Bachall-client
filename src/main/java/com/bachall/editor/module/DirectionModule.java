package com.bachall.editor.module;

import net.minecraft.client.MinecraftClient;

public class DirectionModule extends TextModule {
    public DirectionModule() { super("Direction", 4, 76, false); }

    @Override public String icon() { return "compass"; }

    @Override
    protected String text(MinecraftClient c) {
        var p = c.player;
        if (p == null) return "Facing: -";
        String d = p.getHorizontalFacing().asString();
        return "Facing: " + Character.toUpperCase(d.charAt(0)) + d.substring(1);
    }
}
