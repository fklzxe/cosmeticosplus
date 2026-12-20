package dev.cosmeticosplus;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;

/** Capa animada: cada fotograma (escala de grises) se tiñe con los 2 colores y se sube a una textura dinámica. */
public class CapeManager {
    private static final int FRAMES = 8;
    private static final RecolorTexture TEX = new RecolorTexture(new Identifier("cosmeticosplus", "cape_dynamic"), 64, 32);
    private static NativeImage[][] frames;
    private static boolean failed;

    private static void load() {
        NativeImage[][] f = new NativeImage[Cosmetics.CAPES.length][FRAMES];
        for (int s = 0; s < f.length; s++)
            for (int i = 0; i < FRAMES; i++) {
                f[s][i] = RecolorTexture.load(new Identifier("cosmeticosplus", "textures/capes/cape_" + s + "_" + i + ".png"));
                if (f[s][i] == null) { failed = true; return; }
            }
        frames = f;
    }

    /** Textura de capa actual o null si está desactivada. */
    public static Identifier current() {
        CosmeticsConfig c = CosmeticsConfig.I;
        if (!c.cape || failed) return null;
        if (frames == null) load();
        if (frames == null) return null;
        int style = Math.max(0, Math.min(c.capeStyle, frames.length - 1));
        double frameMs = 120.0 / Math.max(0.1f, c.capeSpeed);
        int frame = (int) ((System.currentTimeMillis() / frameMs) % FRAMES);
        int[] col = CosmeticsConfig.colors(c.capeP, c.capeS, c.capeRainbow);
        return TEX.update(frames[style][frame], style * FRAMES + frame, col[0], col[1]);
    }
}
