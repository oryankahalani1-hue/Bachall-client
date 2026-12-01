package com.bachall.editor.module;

import net.minecraft.client.MinecraftClient;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ClockModule extends TextModule {
    private static final DateTimeFormatter H24 = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ENGLISH);
    private static final DateTimeFormatter H12 = DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH);

    private final Setting.Mode format = add(new Setting.Mode("Format", 0, "24 hour", "12 hour"));

    public ClockModule() { super("Clock", 4, 58, false); }

    @Override public String icon() { return "clock"; }

    @Override
    protected String text(MinecraftClient c) {
        return LocalTime.now().format(format.index() == 0 ? H24 : H12);
    }
}
