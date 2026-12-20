package dev.cosmeticosplus;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector3f;

import java.nio.file.Files;
import java.nio.file.Path;

/** Configuración persistente (config/cosmeticosplus.json). Cada cosmético tiene 2 colores: Color 1 (el "negro") y Color 2 (el "blanco"). */
public class CosmeticsConfig {
    // Alas
    public boolean wings = true;
    public int wingStyle = 0;
    public int wingP = 0x08080C, wingS = 0xE9ECF4;
    public boolean wingRainbow = false;
    public float wingScale = 1f, wingSpeed = 1f;
    // Aura
    public boolean aura = true;
    public int auraStyle = 0;
    public int auraP = 0xA855F7, auraS = 0x38BDF8;
    public boolean auraRainbow = false;
    public float auraDensity = 1f;
    // Capa
    public boolean cape = true;
    public int capeStyle = 0;
    public int capeP = 0x14083F, capeS = 0xE9D5FF;
    public boolean capeRainbow = false;
    public float capeSpeed = 1f;
    // HUD
    public boolean hud = true;
    public float hudX = 6, hudY = 6, hudScale = 1f, hudOpacity = 0.7f;
    public int hudColor = 0xC77DFF;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("cosmeticosplus.json");
    public static CosmeticsConfig I = load();

    public static CosmeticsConfig load() {
        try {
            if (Files.exists(PATH)) {
                CosmeticsConfig c = GSON.fromJson(Files.readString(PATH), CosmeticsConfig.class);
                if (c != null) return c;
            }
        } catch (Exception ignored) {}
        return new CosmeticsConfig();
    }

    public static void save() {
        try { Files.writeString(PATH, GSON.toJson(I)); } catch (Exception ignored) {}
    }

    /** {Color1, Color2} en RGB; con arcoíris los colores ciclan solos. */
    public static int[] colors(int p, int s, boolean rainbow) {
        if (!rainbow) return new int[]{p, s};
        float h = (System.currentTimeMillis() % 6000L) / 6000f;
        return new int[]{MathHelper.hsvToRgb(h, 0.9f, 1f), MathHelper.hsvToRgb((h + 0.5f) % 1f, 0.7f, 1f)};
    }

    public static Vector3f vec(int rgb) {
        return new Vector3f(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f);
    }
}
