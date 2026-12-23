
package com.pvptrainer;

import com.pvptrainer.config.VisualConfig;
import com.pvptrainer.input.VisualKeyBinds;
import com.pvptrainer.render.VisualRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public final class VisualScannerMod implements ClientModInitializer {
    public static VisualConfig config;
    public static VisualScannerMod INSTANCE;

    @Override
    public void onInitializeClient() {
        INSTANCE = this;
        config = VisualConfig.load();
        VisualKeyBinds.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            VisualKeyBinds.tick(client);
            VisualRenderer.tick(client);
        });

        WorldRenderEvents.AFTER_ENTITIES.register(VisualRenderer::render);
    }
} 
