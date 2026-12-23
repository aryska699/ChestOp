package com.pvptrainer.input;

import com.pvptrainer.VisualScannerMod;
import com.pvptrainer.config.VisualConfig;
import com.pvptrainer.ui.VisualScreen;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class VisualKeyBinds {
    private static KeyBinding openMenu;
    private static boolean bindWasDown = false;

    private VisualKeyBinds() {
    }

    public static void register() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualscanner.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.categories.visualscanner"
        ));
    }

    public static void tick(MinecraftClient client) {
        VisualConfig cfg = VisualScannerMod.config;
        while (openMenu.wasPressed()) {
            if (client.currentScreen == null && client.player != null) {
                client.setScreen(new VisualScreen(cfg));
            }
        }

        if (client.currentScreen != null || client.getWindow() == null) {
            bindWasDown = false;
            return;
        }

        long handle = client.getWindow().getHandle();
        if (cfg.bindKey != GLFW.GLFW_KEY_UNKNOWN) {
            boolean down = GLFW.glfwGetKey(handle, cfg.bindKey) == GLFW.GLFW_PRESS;
            if (down && !bindWasDown) {
                cfg.enabled = !cfg.enabled;
                cfg.save();
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("Visual Scanner: " + (cfg.enabled ? "ON" : "OFF")), true);
                }
            }
            bindWasDown = down;
        }
    }

    public static String getKeyName(int key) {
        if (key == GLFW.GLFW_KEY_UNKNOWN || key <= 0) return "NONE";
        String n = GLFW.glfwGetKeyName(key, 0);
        return n != null ? n.toUpperCase() : "KEY_" + key;
    }
} 
