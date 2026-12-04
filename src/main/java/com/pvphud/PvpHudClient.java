package com.pvphud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

public class PvpHudClient implements ClientModInitializer {
    public static KeyBinding openKey;

    // CPS
    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static final Deque<Long> rightClicks = new ArrayDeque<>();
    private static boolean leftWas, rightWas;

    // Combo
    public static int combo = 0;
    private static long lastHit = 0;
    private static int lastHurtTime = 0;

    @Override
    public void onInitializeClient() {
        HudConfig.load();
        PlaytimeTracker.load();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pvphud.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> PlaytimeTracker.onJoin(client));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> PlaytimeTracker.onDisconnect());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> PlaytimeTracker.save());
        HudRenderCallback.EVENT.register(HudRenderer::render);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity) {
                combo++;
                lastHit = System.currentTimeMillis();
            }
            return ActionResult.PASS;
        });
    }

    private void onTick(MinecraftClient client) {
        while (openKey.wasPressed()) {
            client.setScreen(new ConfigScreen(client.currentScreen));
        }
        if (client.player == null) return;
        PlaytimeTracker.tick();

        long now = System.currentTimeMillis();

        boolean left = client.options.attackKey.isPressed();
        if (left && !leftWas) leftClicks.add(now);
        leftWas = left;

        boolean right = client.options.useKey.isPressed();
        if (right && !rightWas) rightClicks.add(now);
        rightWas = right;

        prune(leftClicks, now);
        prune(rightClicks, now);

        // Combo zera se você levar dano ou ficar 3s sem acertar
        int hurt = client.player.hurtTime;
        if (hurt > lastHurtTime) combo = 0;
        lastHurtTime = hurt;
        if (combo > 0 && now - lastHit > 3000) combo = 0;
    }

    private static void prune(Deque<Long> q, long now) {
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst();
    }

    public static int leftCps() { return leftClicks.size(); }
    public static int rightCps() { return rightClicks.size(); }
}
