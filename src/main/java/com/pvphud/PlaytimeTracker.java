package com.pvphud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Conta o tempo da sessão atual e o total acumulado por servidor (salvo em config/pvphud_playtime.json). */
public class PlaytimeTracker {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvphud_playtime.json");

    private static Map<String, Long> totals = new HashMap<>();
    private static String currentKey = null;
    private static long sessionStart, lastTick, lastSave;

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Type t = new TypeToken<Map<String, Long>>() {}.getType();
                Map<String, Long> m = GSON.fromJson(Files.readString(FILE), t);
                if (m != null) totals = m;
            }
        } catch (Exception e) {
            System.err.println("[PvPHUD] Falha ao ler tempo de jogo: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(totals));
        } catch (Exception e) {
            System.err.println("[PvPHUD] Falha ao salvar tempo de jogo: " + e);
        }
    }

    public static void onJoin(MinecraftClient mc) {
        currentKey = resolveKey(mc);
        long now = System.currentTimeMillis();
        sessionStart = lastTick = lastSave = now;
        totals.putIfAbsent(currentKey, 0L);
    }

    public static void onDisconnect() {
        save();
        currentKey = null;
    }

    public static void tick() {
        if (currentKey == null) return;
        long now = System.currentTimeMillis();
        long delta = Math.min(now - lastTick, 2000); // evita saltos grandes (ex.: travadas)
        lastTick = now;
        totals.merge(currentKey, delta, Long::sum);
        if (now - lastSave > 30_000) {
            save();
            lastSave = now;
        }
    }

    private static String resolveKey(MinecraftClient mc) {
        if (mc.getCurrentServerEntry() != null) return mc.getCurrentServerEntry().address;
        if (mc.getServer() != null) return "Singleplayer: " + mc.getServer().getSaveProperties().getLevelName();
        return "Desconhecido";
    }

    public static boolean active() { return currentKey != null; }
    public static String serverName() { return currentKey == null ? "-" : currentKey; }
    public static long sessionMs() { return currentKey == null ? 0 : System.currentTimeMillis() - sessionStart; }
    public static long totalMs() { return currentKey == null ? 0 : totals.getOrDefault(currentKey, 0L); }

    public static String format(long ms) {
        long s = ms / 1000;
        long h = s / 3600, m = (s % 3600) / 60, sec = s % 60;
        if (h > 0) return String.format("%dh %02dm %02ds", h, m, sec);
        if (m > 0) return String.format("%dm %02ds", m, sec);
        return sec + "s";
    }
}
