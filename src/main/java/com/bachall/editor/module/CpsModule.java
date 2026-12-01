package com.bachall.editor.module;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

/** Clicks-per-second counter. Polls the mouse buttons each tick and counts presses in the last second. */
public class CpsModule extends TextModule {
    private final Deque<Long> left = new ArrayDeque<>();
    private final Deque<Long> right = new ArrayDeque<>();
    private boolean lastLeft, lastRight;
    private final Setting.Bool showRight = add(new Setting.Bool("Show Right Click", true));

    public CpsModule() { super("CPS", 4, 40); }

    @Override
    public void tick(MinecraftClient client) {
        long window = client.getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (l && !lastLeft) left.add(now);
        if (r && !lastRight) right.add(now);
        lastLeft = l;
        lastRight = r;
        prune(left, now);
        prune(right, now);
    }

    private static void prune(Deque<Long> q, long now) {
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst();
    }

    @Override public String icon() { return "mouse"; }

    @Override
    protected String text(MinecraftClient c) {
        return showRight.get() ? "CPS: " + left.size() + " | " + right.size() : "CPS: " + left.size();
    }
}
