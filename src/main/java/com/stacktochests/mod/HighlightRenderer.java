package com.stacktochests.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@SideOnly(Side.CLIENT)
public class HighlightRenderer {

    private static final long LIFETIME_MS = 2000L; // visible for ~2 seconds

    private static class Entry {
        final BlockPos pos;
        long expiresAt;
        Entry(BlockPos pos, long expiresAt) {
            this.pos = pos;
            this.expiresAt = expiresAt;
        }
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();

    public static void addHighlights(List<BlockPos> positions) {
        long now = System.currentTimeMillis();
        for (BlockPos pos : positions) {
            boolean updated = false;
            for (Entry e : ENTRIES) {
                if (e.pos.equals(pos)) {
                    e.expiresAt = now + LIFETIME_MS;
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                ENTRIES.add(new Entry(pos, now + LIFETIME_MS));
            }
        }
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (ENTRIES.isEmpty()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) return;

        // cleanup expired
        long now = System.currentTimeMillis();
        Iterator<Entry> it = ENTRIES.iterator();
        while (it.hasNext()) {
            if (it.next().expiresAt <= now) it.remove();
        }
        if (ENTRIES.isEmpty()) return;

        double partialTicks = event.getPartialTicks();
        double dx = mc.player.lastTickPosX + (mc.player.posX - mc.player.lastTickPosX) * partialTicks;
        double dy = mc.player.lastTickPosY + (mc.player.posY - mc.player.lastTickPosY) * partialTicks;
        double dz = mc.player.lastTickPosZ + (mc.player.posZ - mc.player.lastTickPosZ) * partialTicks;

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableDepth(); // draw through walls
        GlStateManager.glLineWidth(2.0F);

        for (Entry e : ENTRIES) {
            AxisAlignedBB bb = new AxisAlignedBB(e.pos).grow(0.002D).offset(-dx, -dy, -dz);
            // Cyan outline
            RenderGlobal.drawSelectionBoundingBox(bb, 0.0F, 1.0F, 1.0F, 0.9F);
        }

        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }
}
