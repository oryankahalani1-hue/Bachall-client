package com.bachall.editor.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

public class SpeedModule extends TextModule {
    private final Setting.Mode unit = add(new Setting.Mode("Unit", 0, "Blocks/s", "km/h"));

    public SpeedModule() { super("Speedometer", 4, 94, false); }

    @Override public String icon() { return "speed"; }

    @Override
    protected String text(MinecraftClient c) {
        var p = c.player;
        if (p == null) return "0.0 b/s";
        Vec3d v = p.getVelocity();
        double bps = Math.sqrt(v.x * v.x + v.z * v.z) * 20.0;
        if (unit.index() == 1) return String.format(Locale.ROOT, "%.1f km/h", bps * 3.6);
        return String.format(Locale.ROOT, "%.1f b/s", bps);
    }
}
