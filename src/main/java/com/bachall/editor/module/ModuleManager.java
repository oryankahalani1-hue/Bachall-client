package com.bachall.editor.module;

import com.bachall.editor.gui.HudEditorScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.List;

public class ModuleManager {
    private final List<Module> modules = List.of(
            new FpsModule(),
            new CoordsModule(),
            new CpsModule(),
            new KeystrokesModule(),
            new ClockModule(),
            new DirectionModule(),
            new SpeedModule()
    );

    public ModuleManager() { Config.load(modules); }

    public List<Module> getModules() { return modules; }

    public void save() { Config.save(modules); }

    public boolean profileExists(int slot) { return Config.profileExists(slot); }
    public void saveProfile(int slot) { Config.save(modules, Config.profilePath(slot)); }

    public void loadProfile(int slot) {
        Config.load(modules, Config.profilePath(slot));
        save();
    }

    public void tick(MinecraftClient client) {
        for (Module m : modules) {
            m.tick(client);
            if (m.x == Module.UNSET || m.y == Module.UNSET) m.resetPosition(client);
        }
    }

    public void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        // The editor draws the modules itself, so skip the normal HUD pass while it's open.
        if (client.currentScreen instanceof HudEditorScreen) return;
        for (Module m : modules) {
            if (m.isEnabled() && m.x != Module.UNSET) m.render(context, client, m.x, m.y);
        }
    }
}
