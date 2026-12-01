package com.bachall.editor.module;

import net.minecraft.client.MinecraftClient;

public class FpsModule extends TextModule {
    public FpsModule() { super("FPS", 4, 4); }
    @Override public String icon() { return "fps"; }
    @Override protected String text(MinecraftClient c) { return c.getCurrentFps() + " FPS"; }
}
