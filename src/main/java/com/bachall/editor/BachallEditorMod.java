package com.bachall.editor;

import com.bachall.editor.gui.BachallTitleScreen;
import com.bachall.editor.gui.ModuleScreen;
import com.bachall.editor.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class BachallEditorMod implements ClientModInitializer {
    public static final String MOD_ID = "bachall_editor";
    public static ModuleManager MODULES;
    private static KeyBinding openGui;

    @Override
    public void onInitializeClient() {
        MODULES = new ModuleManager();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bachall_editor.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MODULES.tick(client);
            while (openGui.wasPressed()) {
                client.setScreen(new ModuleScreen(null));
            }
            // Swap the vanilla main menu for the styled one (can be turned off in the menu).
            if (Theme.customTitle() && client.currentScreen instanceof TitleScreen) {
                client.setScreen(new BachallTitleScreen());
            }
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.of(MOD_ID, "hud"),
                (context, tickCounter) -> MODULES.renderHud(context));
    }
}
