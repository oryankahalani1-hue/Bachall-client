package com.bachall.editor.module;

import com.bachall.editor.Theme;
import com.bachall.editor.gui.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class TextModule extends Module {
    protected final Setting.Bool background = add(new Setting.Bool("Background", true));
    protected final Setting.Bool accentBar = add(new Setting.Bool("Accent Bar", true));
    protected final Setting.Bool shadow = add(new Setting.Bool("Text Shadow", true));
    protected final Setting.Slider opacity = add(new Setting.Slider("Opacity", 0.1f, 1f, 0.05f, 0.55f));

    protected TextModule(String name, int defX, int defY) { this(name, defX, defY, true); }

    protected TextModule(String name, int defX, int defY, boolean enabledByDefault) {
        super(name, enabledByDefault, defX, defY);
    }

    protected abstract String text(MinecraftClient client);

    @Override public int width(MinecraftClient c) { return c.textRenderer.getWidth(text(c)) + 10; }
    @Override public int height(MinecraftClient c) { return 14; }

    @Override
    public void render(DrawContext ctx, MinecraftClient c, int x, int y) {
        int w = width(c), h = height(c);
        if (background.get()) {
            Draw.roundRect(ctx, x, y, w, h, 3, ((int) (opacity.get() * 255) << 24) | 0x10101A);
        }
        if (accentBar.get()) {
            // The hue follows screen height so stacked elements flow together.
            ctx.fillGradient(x + 2, y + 3, x + 4, y + h - 3, Theme.accent(y / 400f), Theme.accent((y + h) / 400f));
        }
        ctx.drawText(c.textRenderer, text(c), x + 6, y + 3, 0xFFFFFFFF, shadow.get());
    }
}
