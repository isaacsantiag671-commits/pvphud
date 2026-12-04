package com.pvphud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class HudConfig {
    public boolean fps = true;
    public boolean cps = true;
    public boolean ping = true;
    public boolean coords = false;
    public boolean armor = true;
    public boolean combo = true;
    public boolean keystrokes = true;
    public boolean background = true;
    public boolean playtime = true;
    public boolean hologram = false;
    public int x = 6;
    public int y = 6;
    public float scale = 1.0f;
    public int colorIndex = 0;

    public static final int[] COLORS = {0xFFFFFF, 0x55FF55, 0x55FFFF, 0xFFAA00, 0xFF5555, 0xFF55FF};
    public static final String[] COLOR_NAMES = {"Branco", "Verde", "Ciano", "Laranja", "Vermelho", "Rosa"};

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvphud.json");
    public static HudConfig INSTANCE = new HudConfig();

    public int color() { return 0xFF000000 | COLORS[Math.floorMod(colorIndex, COLORS.length)]; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                HudConfig c = GSON.fromJson(Files.readString(FILE), HudConfig.class);
                if (c != null) INSTANCE = c;
            }
        } catch (Exception e) {
            System.err.println("[PvPHUD] Falha ao ler config: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (Exception e) {
            System.err.println("[PvPHUD] Falha ao salvar config: " + e);
        }
    }
}
