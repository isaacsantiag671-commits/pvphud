package com.pvphud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class HudRenderer {
    private static final int HOLO_W = 50, HOLO_H = 80;
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        draw(ctx, mc);
    }

    /** Também usado pelo painel de config para pré-visualização. */
    public static void draw(DrawContext ctx, MinecraftClient mc) {
        HudConfig c = HudConfig.INSTANCE;
        TextRenderer tr = mc.textRenderer;

        List<String> lines = new ArrayList<>();
        if (c.fps) lines.add("FPS: " + mc.getCurrentFps());
        if (c.cps) lines.add("CPS: " + PvpHudClient.leftCps() + " | " + PvpHudClient.rightCps());
        if (c.ping) lines.add("Ping: " + ping(mc) + " ms");
        if (c.combo) lines.add("Combo: " + PvpHudClient.combo);
        if (c.coords) {
            lines.add(String.format("XYZ: %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }
        if (c.playtime && PlaytimeTracker.active()) {
            lines.add("Sessão: " + PlaytimeTracker.format(PlaytimeTracker.sessionMs()));
            lines.add("Total aqui: " + PlaytimeTracker.format(PlaytimeTracker.totalMs()));
        }

        int lineH = 11;
        int textW = 0;
        for (String s : lines) textW = Math.max(textW, tr.getWidth(s));
        int blockH = lines.size() * lineH;

        int keysH = c.keystrokes ? 18 * 3 + 2 : 0;
        int armorH = c.armor ? 18 : 0;
        int holoH = c.hologram ? HOLO_H : 0;
        int totalW = Math.max(textW, Math.max(c.keystrokes ? 56 : 0,
                Math.max(c.armor ? 18 * 4 : 0, c.hologram ? HOLO_W : 0)));
        int totalH = blockH
                + (keysH > 0 ? keysH + 4 : 0)
                + (armorH > 0 ? armorH + 4 : 0)
                + (holoH > 0 ? holoH + 4 : 0);
        if (totalH == 0) return;

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(c.scale, c.scale);
        int x = Math.round(c.x / c.scale);
        int y = Math.round(c.y / c.scale);

        if (c.background) ctx.fill(x - 3, y - 3, x + totalW + 3, y + totalH + 1, 0x66000000);

        int cy = y;
        for (String s : lines) {
            ctx.drawTextWithShadow(tr, s, x, cy, c.color());
            cy += lineH;
        }

        if (c.keystrokes) {
            cy += 4;
            drawKeys(ctx, mc, tr, x, cy);
            cy += keysH;
        }

        if (c.armor) {
            cy += 4;
            int ax = x;
            for (EquipmentSlot slot : ARMOR) {
                ItemStack st = mc.player.getEquippedStack(slot);
                if (!st.isEmpty()) {
                    ctx.drawItem(st, ax, cy);
                    ctx.drawStackOverlay(tr, st, ax, cy);
                }
                ax += 18;
            }
            cy += armorH;
        }

        if (c.hologram) {
            cy += 4;
            drawHologram(ctx, mc, x, cy);
        }
        ctx.getMatrices().popMatrix();
    }

    /** Boneco do jogador com moldura "holográfica" (ciano translúcido + linhas) que olha de um lado pro outro. */
    private static void drawHologram(DrawContext ctx, MinecraftClient mc, int x, int y) {
        int x2 = x + HOLO_W, y2 = y + HOLO_H;
        ctx.fill(x, y, x2, y2, 0x4400BBFF);
        for (int ly = y; ly < y2; ly += 2) ctx.fill(x, ly, x2, ly + 1, 0x2200FFFF);
        ctx.drawBorder(x, y, HOLO_W, HOLO_H, 0xAA55FFFF);
        ctx.fill(x + 8, y2 - 5, x2 - 8, y2 - 3, 0xAA55FFFF); // base do holograma

        float t = (System.currentTimeMillis() % 6000L) / 6000f * (float) (Math.PI * 2);
        float lookX = x + HOLO_W / 2f + (float) Math.sin(t) * 50f;
        InventoryScreen.drawEntity(ctx, x, y, x2, y2, 30, 0.0625f, lookX, y + 20f, mc.player);
    }

    private static void drawKeys(DrawContext ctx, MinecraftClient mc, TextRenderer tr, int x, int y) {
        var o = mc.options;
        key(ctx, tr, "W", x + 19, y, 17, 17, o.forwardKey.isPressed());
        key(ctx, tr, "A", x, y + 18, 17, 17, o.leftKey.isPressed());
        key(ctx, tr, "S", x + 19, y + 18, 17, 17, o.backKey.isPressed());
        key(ctx, tr, "D", x + 38, y + 18, 17, 17, o.rightKey.isPressed());
        key(ctx, tr, "L " + PvpHudClient.leftCps(), x, y + 36, 27, 17, o.attackKey.isPressed());
        key(ctx, tr, "R " + PvpHudClient.rightCps(), x + 28, y + 36, 27, 17, o.useKey.isPressed());
    }

    private static void key(DrawContext ctx, TextRenderer tr, String label, int x, int y, int w, int h, boolean down) {
        ctx.fill(x, y, x + w, y + h, down ? 0xAAFFFFFF : 0x66000000);
        int tw = tr.getWidth(label);
        ctx.drawText(tr, label, x + (w - tw) / 2, y + (h - 8) / 2, down ? 0xFF000000 : 0xFFFFFFFF, false);
    }

    private static int ping(MinecraftClient mc) {
        if (mc.getNetworkHandler() == null) return 0;
        PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return e == null ? 0 : e.getLatency();
    }
}
