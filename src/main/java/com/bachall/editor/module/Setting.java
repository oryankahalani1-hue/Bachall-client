package com.bachall.editor.module;

import java.util.List;
import java.util.Locale;

/** A per-module option shown on the module's settings page and saved in the config. */
public abstract class Setting {
    public final String name;

    protected Setting(String name) { this.name = name; }

    public abstract String serialize();
    public abstract void deserialize(String s);

    /** On/off option. */
    public static final class Bool extends Setting {
        private boolean value;

        public Bool(String name, boolean def) {
            super(name);
            this.value = def;
        }

        public boolean get() { return value; }
        public void toggle() { value = !value; }
        @Override public String serialize() { return Boolean.toString(value); }
        @Override public void deserialize(String s) { value = Boolean.parseBoolean(s); }
    }

    /** Number between min and max, snapped to step. */
    public static final class Slider extends Setting {
        public final float min, max, step;
        private float value;

        public Slider(String name, float min, float max, float step, float def) {
            super(name);
            this.min = min;
            this.max = max;
            this.step = step;
            set(def);
        }

        public float get() { return value; }

        public void set(float v) {
            if (step > 0f) v = min + Math.round((v - min) / step) * step;
            value = Math.max(min, Math.min(max, v));
        }

        public float fraction() { return max > min ? (value - min) / (max - min) : 0f; }

        public void setFraction(float f) {
            f = Math.max(0f, Math.min(1f, f));
            set(min + f * (max - min));
        }

        public String display() {
            return String.format(Locale.ROOT, step >= 1f ? "%.0f" : "%.2f", value);
        }

        @Override public String serialize() { return Float.toString(value); }

        @Override
        public void deserialize(String s) {
            try { set(Float.parseFloat(s)); } catch (NumberFormatException ignored) {}
        }
    }

    /** Pick one of several named options (click to cycle). */
    public static final class Mode extends Setting {
        public final List<String> options;
        private int index;

        public Mode(String name, int def, String... options) {
            super(name);
            this.options = List.of(options);
            this.index = Math.max(0, Math.min(def, this.options.size() - 1));
        }

        public int index() { return index; }
        public String get() { return options.get(index); }
        public void next() { index = (index + 1) % options.size(); }
        @Override public String serialize() { return Integer.toString(index); }

        @Override
        public void deserialize(String s) {
            try {
                int i = Integer.parseInt(s);
                if (i >= 0 && i < options.size()) index = i;
            } catch (NumberFormatException ignored) {}
        }
    }
}
