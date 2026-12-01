package com.bachall.editor.module;

/** Which column of the menu a module is shown in. Empty categories are hidden automatically. */
public enum Category {
    HUD("HUD"),
    VISUALS("Visuals"),
    CLIENT("Client");

    public final String label;

    Category(String label) { this.label = label; }
}
