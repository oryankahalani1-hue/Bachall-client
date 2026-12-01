package com.bachall.editor.gui;

import com.bachall.editor.BachallEditorMod;
import com.bachall.editor.Theme;
import com.bachall.editor.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Drag-and-drop HUD layout editor with edge/center snapping and guide lines.
 * Mouse state is polled from GLFW each frame, which keeps this screen independent of the
 * Screen mouse-event signatures that changed in recent versions.
 */
public class HudEditorScreen extends Screen {
    private static final int SNAP = 5;

    private final Screen parent;
    private Module dragging;
    private int offX, offY;
    private int guideX = -1, guideY = -1;
    private boolean wasDown = true; // ignore the click that opened this screen

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int y = height - 30;
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> {
            for (Module m : BachallEditorMod.MODULES.getModules()) m.resetPosition(client);
        }).dimensions(width / 2 - 104, y, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 + 4, y, 100, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        List<Module> modules = BachallEditorMod.MODULES.getModules();
        boolean down = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

        if (down && !wasDown) {
            boolean overButton = false;
            for (Element e : children()) {
                if (e.isMouseOver(mouseX, mouseY)) overButton = true;
            }
            if (!overButton) {
                for (int i = modules.size() - 1; i >= 0; i--) {
                    Module m = modules.get(i);
                    if (m.isEnabled() && hit(m, mouseX, mouseY)) {
                        dragging = m;
                        offX = mouseX - m.x;
                        offY = mouseY - m.y;
                        break;
                    }
                }
            }
        }

        guideX = -1;
        guideY = -1;
        if (down && dragging != null) {
            int w = dragging.width(client), h = dragging.height(client);
            int nx = clamp(mouseX - offX, 0, Math.max(0, width - w));
            int ny = clamp(mouseY - offY, 0, Math.max(0, height - h));

            if (Math.abs(nx + w / 2 - width / 2) <= SNAP) { nx = width / 2 - w / 2; guideX = width / 2; }
            else if (nx <= SNAP) nx = 0;
            else if (Math.abs(nx - (width - w)) <= SNAP) nx = width - w;

            if (Math.abs(ny + h / 2 - height / 2) <= SNAP) { ny = height / 2 - h / 2; guideY = height / 2; }
            else if (ny <= SNAP) ny = 0;
            else if (Math.abs(ny - (height - h)) <= SNAP) ny = height - h;

            dragging.x = nx;
            dragging.y = ny;
        }

        if (!down && wasDown && dragging != null) {
            dragging = null;
            BachallEditorMod.MODULES.save();
        }
        wasDown = down;

        int guide = Theme.alpha(Theme.accent(0f), 0x90);
        if (guideX >= 0) ctx.fill(guideX, 0, guideX + 1, height, guide);
        if (guideY >= 0) ctx.fill(0, guideY, width, guideY + 1, guide);

        for (Module m : modules) {
            if (!m.isEnabled()) continue;
            m.render(ctx, client, m.x, m.y);
            boolean active = m == dragging || (dragging == null && hit(m, mouseX, mouseY));
            int color = active ? Theme.accent(0f) : Theme.alpha(Theme.accent(0.3f), 0x60);
            outline(ctx, m.x - 1, m.y - 1, m.width(client) + 2, m.height(client) + 2, color);
        }

        Text hint = Text.literal("Drag elements to move them  |  Esc to go back");
        ctx.drawText(textRenderer, hint, (width - textRenderer.getWidth(hint)) / 2, 8, 0xFFFFFFFF, true);
    }

    private boolean hit(Module m, int mx, int my) {
        return mx >= m.x && mx < m.x + m.width(client) && my >= m.y && my < m.y + m.height(client);
    }

    private static int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }

    private static void outline(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public void close() {
        dragging = null;
        BachallEditorMod.MODULES.save();
        client.setScreen(parent);
    }
}
