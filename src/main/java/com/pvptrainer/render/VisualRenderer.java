package com.pvptrainer.render;

import com.pvptrainer.VisualScannerMod;
import com.pvptrainer.config.VisualConfig;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.render.WorldRenderContext;

import java.util.ArrayList;
import java.util.List;

public final class VisualRenderer {
    private static final List<BlockPos> FOUND = new ArrayList<>();
    private static int scanTimer = 0;
    private static final int SCAN_INTERVAL = 3;

    private VisualRenderer() {
    }

    public static void tick(MinecraftClient client) {
        if (!VisualScannerMod.config.enabled) {
            FOUND.clear();
            return;
        }
        if (client.player == null || client.world == null) return;
        if (++scanTimer < SCAN_INTERVAL) return;
        scanTimer = 0;
        scan(client.world, client.player, VisualScannerMod.config);
    }

    private static void scan(World world, ClientPlayerEntity player, VisualConfig cfg) {
        FOUND.clear();
        int r = cfg.range;
        BlockPos center = player.getBlockPos();

        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                for (int y = -r / 2; y <= r / 2; y++) {
                    BlockPos pos = center.add(x, y, z);
                    if (!world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) continue;
                    Block b = world.getBlockState(pos).getBlock();
                    if (matches(b, cfg)) {
                        FOUND.add(pos.toImmutable());
                    }
                }
            }
        }
    }

    private static boolean matches(Block b, VisualConfig cfg) {
        if (b == Blocks.CHEST && cfg.scanChests) return true;
        if (b == Blocks.TRAPPED_CHEST && cfg.scanTrappedChests) return true;
        if ((b == Blocks.SHULKER_BOX
                || b == Blocks.WHITE_SHULKER_BOX || b == Blocks.ORANGE_SHULKER_BOX
                || b == Blocks.MAGENTA_SHULKER_BOX || b == Blocks.LIGHT_BLUE_SHULKER_BOX
                || b == Blocks.YELLOW_SHULKER_BOX || b == Blocks.LIME_SHULKER_BOX
                || b == Blocks.PINK_SHULKER_BOX || b == Blocks.GRAY_SHULKER_BOX
                || b == Blocks.LIGHT_GRAY_SHULKER_BOX || b == Blocks.CYAN_SHULKER_BOX
                || b == Blocks.PURPLE_SHULKER_BOX || b == Blocks.BLUE_SHULKER_BOX
                || b == Blocks.BROWN_SHULKER_BOX || b == Blocks.GREEN_SHULKER_BOX
                || b == Blocks.RED_SHULKER_BOX || b == Blocks.BLACK_SHULKER_BOX)
                && cfg.scanShulkers) return true;
        if (b == Blocks.BARREL && cfg.scanBarrels) return true;
        if (b == Blocks.ENDER_CHEST && cfg.scanEnderChests) return true;
        return false;
    }

    public static void render(WorldRenderContext ctx) {
        VisualConfig cfg = VisualScannerMod.config;
        if (!cfg.enabled || FOUND.isEmpty()) return;

        MatrixStack matrices = ctx.matrixStack();
        VertexConsumerProvider consumers = ctx.consumers();
        if (matrices == null || consumers == null) return;

        VertexConsumer vc = consumers.getBuffer(RenderLayer.getLines());
        int rgb = cfg.color;

        for (BlockPos pos : FOUND) {
            Box box = new Box(pos).expand(0.002);
            WorldRenderer.drawBox(matrices, vc, box,
                    ((rgb >> 16) & 0xFF) / 255f,
                    ((rgb >> 8) & 0xFF) / 255f,
                    (rgb & 0xFF) / 255f,
                    1.0f);
        }
    }
} 
