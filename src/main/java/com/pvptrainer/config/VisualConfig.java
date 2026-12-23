package com.pvptrainer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class VisualConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("visualscanner.json");

    public boolean enabled = false;
    public int range = 64;
    public int color = 0x00FFAA;
    public float thickness = 1.5f;

    public boolean scanChests = true;
    public boolean scanTrappedChests = true;
    public boolean scanShulkers = true;
    public boolean scanBarrels = false;
    public boolean scanEnderChests = false;

    public boolean tracers = false;
    public boolean labels = false;

    public int bindKey = GLFW.GLFW_KEY_C;
    public boolean showHud = true;

    public static VisualConfig load() {
        if (!Files.exists(PATH)) {
            VisualConfig c = new VisualConfig();
            c.save();
            return c;
        }
        try {
            String json = Files.readString(PATH);
            VisualConfig c = GSON.fromJson(json, VisualConfig.class);
            return c != null ? c : new VisualConfig();
        } catch (IOException e) {
            return new VisualConfig();
        }
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(this));
        } catch (IOException ignored) {
        }
    }
} 
