package dev.cosmeticosplus;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.InputStream;

/**
 * Textura dinámica: toma una imagen en escala de grises (luminancia) y la tiñe con un degradado
 * Color 1 (luminancia 0, "negro") -> Color 2 (luminancia 1, "blanco").
 */
public class RecolorTexture {
    private final Identifier id;
    private final int w, h;
    private NativeImageBackedTexture tex;
    private int lastKey = Integer.MIN_VALUE, lp = -1, ls = -1;
    private long lastMs;

    public RecolorTexture(Identifier id, int w, int h) { this.id = id; this.w = w; this.h = h; }

    public static NativeImage load(Identifier res) {
        try (InputStream in = MinecraftClient.getInstance().getResourceManager().open(res)) {
            return NativeImage.read(in);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /** key identifica la imagen fuente (estilo/fotograma); p y s son RGB. */
    public Identifier update(NativeImage src, int key, int p, int s) {
        long now = System.currentTimeMillis();
        boolean colorsChanged = p != lp || s != ls;
        if (tex == null) {
            tex = new NativeImageBackedTexture(w, h, false);
            MinecraftClient.getInstance().getTextureManager().registerTexture(id, tex);
            lastKey = Integer.MIN_VALUE;
            colorsChanged = true;
        }
        if (key != lastKey || (colorsChanged && now - lastMs >= 40)) {
            NativeImage dst = tex.getImage();
            for (int y = 0; y < h; y++)
                for (int x = 0; x < w; x++) {
                    int c = src.getColor(x, y);              // ABGR
                    int a = c >>> 24, lum = c & 255;
                    float t = lum / 255f;
                    int r = (int) (((p >> 16) & 255) * (1 - t) + ((s >> 16) & 255) * t);
                    int g = (int) (((p >> 8) & 255) * (1 - t) + ((s >> 8) & 255) * t);
                    int b = (int) ((p & 255) * (1 - t) + (s & 255) * t);
                    dst.setColor(x, y, (a << 24) | (b << 16) | (g << 8) | r);
                }
            tex.upload();
            lastKey = key; lp = p; ls = s; lastMs = now;
        }
        return id;
    }
}
