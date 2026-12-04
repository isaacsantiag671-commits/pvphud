package com.pvphud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ConfigScreen extends Screen {
    private static final int W = 108, H = 20, GAP = 2;
    private final Screen parent;
    private int cell = 0;
    private int gridLeft, gridTop;

    public ConfigScreen(Screen parent) {
        super(Text.literal("PvP HUD - Painel"));
        this.parent = parent;
    }

    private int cx() { return gridLeft + (cell % 2) * (W + 4); }
    private int cy() { return gridTop + (cell / 2) * (H + GAP); }

    @Override
    protected void init() {
        HudConfig c = HudConfig.INSTANCE;
        cell = 0;
        gridLeft = Math.max(width / 2 + 4, width - 2 * W - 12);
        gridTop = 34;

        toggle("FPS", () -> c.fps, v -> c.fps = v);
        toggle("CPS", () -> c.cps, v -> c.cps = v);
        toggle("Ping", () -> c.ping, v -> c.ping = v);
        toggle("Combo", () -> c.combo, v -> c.combo = v);
        toggle("Coords", () -> c.coords, v -> c.coords = v);
        toggle("Armadura", () -> c.armor, v -> c.armor = v);
        toggle("Teclas", () -> c.keystrokes, v -> c.keystrokes = v);
        toggle("Fundo", () -> c.background, v -> c.background = v);
        toggle("Tempo server", () -> c.playtime, v -> c.playtime = v);
        toggle("Holograma", () -> c.hologram, v -> c.hologram = v);

        addDrawableChild(ButtonWidget.builder(Text.literal("Cor: " + HudConfig.COLOR_NAMES[c.colorIndex]), b -> {
            c.colorIndex = (c.colorIndex + 1) % HudConfig.COLORS.length;
            b.setMessage(Text.literal("Cor: " + HudConfig.COLOR_NAMES[c.colorIndex]));
        }).dimensions(cx(), cy(), W, H).build());
        cell++;

        stepper("Escala", () -> String.format("%.1fx", c.scale),
                () -> c.scale = Math.max(0.5f, Math.round((c.scale - 0.1f) * 10) / 10f),
                () -> c.scale = Math.min(2.0f, Math.round((c.scale + 0.1f) * 10) / 10f));
        stepper("X", () -> String.valueOf(c.x),
                () -> c.x = Math.max(0, c.x - 5), () -> c.x = Math.min(width, c.x + 5));
        stepper("Y", () -> String.valueOf(c.y),
                () -> c.y = Math.max(0, c.y - 5), () -> c.y = Math.min(height, c.y + 5));

        addDrawableChild(ButtonWidget.builder(Text.literal("Salvar e fechar"), b -> close())
                .dimensions(width / 2 - 70, height - 26, 140, H).build());
    }

    private void toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(cx(), cy(), W, H).build());
        cell++;
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "§aON" : "§cOFF"));
    }

    /** [-] texto [+] */
    private void stepper(String name, Supplier<String> value, Runnable minus, Runnable plus) {
        int x = cx(), y = cy();
        ButtonWidget mid = ButtonWidget.builder(Text.literal(name + ": " + value.get()), b -> {})
                .dimensions(x + 20, y, W - 40, H).build();
        mid.active = false;
        addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> {
            minus.run();
            mid.setMessage(Text.literal(name + ": " + value.get()));
        }).dimensions(x, y, 18, H).build());
        addDrawableChild(mid);
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
            plus.run();
            mid.setMessage(Text.literal(name + ": " + value.get()));
        }).dimensions(x + W - 18, y, 18, H).build());
        cell++;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFFFF);
        if (client != null && client.player != null) {
            HudRenderer.draw(ctx, client);
        } else {
            ctx.drawTextWithShadow(textRenderer, "Entre em um mundo/servidor para ver a pré-visualização", 8, 40, 0xFFAAAAAA);
        }
    }

    @Override
    public void close() {
        HudConfig.save();
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
