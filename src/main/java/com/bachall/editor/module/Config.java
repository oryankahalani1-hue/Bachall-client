package com.bachall.editor.module;

import com.bachall.editor.Theme;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves theme, module on/off state, module settings and HUD positions to config/bachall_editor.json.
 * Profiles use the same format in config/bachall_profiles/slotN.json.
 */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static class Entry {
        boolean enabled;
        int x, y;
        Map<String, String> settings = new LinkedHashMap<>();
    }

    private static class Data {
        String theme;
        boolean customTitle = true;
        boolean particles = true;
        Map<String, Entry> modules = new LinkedHashMap<>();
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("bachall_editor.json");
    }

    static Path profilePath(int slot) {
        return FabricLoader.getInstance().getConfigDir().resolve("bachall_profiles").resolve("slot" + slot + ".json");
    }

    static boolean profileExists(int slot) { return Files.exists(profilePath(slot)); }

    static void load(List<Module> modules) { load(modules, path()); }

    static void save(List<Module> modules) { save(modules, path()); }

    static void load(List<Module> modules, Path p) {
        try {
            if (!Files.exists(p)) return;
            Data data = GSON.fromJson(Files.readString(p), Data.class);
            if (data == null) return;
            if (data.theme != null) {
                try { Theme.setMode(Theme.Mode.valueOf(data.theme)); } catch (IllegalArgumentException ignored) {}
            }
            Theme.setCustomTitle(data.customTitle);
            Theme.setParticles(data.particles);
            if (data.modules == null) return;
            for (Module m : modules) {
                Entry e = data.modules.get(m.getName());
                if (e == null) continue;
                m.setEnabled(e.enabled);
                m.x = e.x;
                m.y = e.y;
                if (e.settings == null) continue;
                for (Setting s : m.settings()) {
                    String v = e.settings.get(s.name);
                    if (v != null) s.deserialize(v);
                }
            }
        } catch (Exception ex) {
            System.err.println("[Bachall Client] Failed to load config: " + ex);
        }
    }

    static void save(List<Module> modules, Path p) {
        try {
            Data data = new Data();
            data.theme = Theme.mode().name();
            data.customTitle = Theme.customTitle();
            data.particles = Theme.particles();
            for (Module m : modules) {
                Entry e = new Entry();
                e.enabled = m.isEnabled();
                e.x = m.x;
                e.y = m.y;
                for (Setting s : m.settings()) e.settings.put(s.name, s.serialize());
                data.modules.put(m.getName(), e);
            }
            Files.createDirectories(p.getParent());
            Files.writeString(p, GSON.toJson(data));
        } catch (Exception ex) {
            System.err.println("[Bachall Client] Failed to save config: " + ex);
        }
    }

    private Config() {}
}
