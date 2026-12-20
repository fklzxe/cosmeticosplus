package dev.cosmeticosplus;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Panel HUD con los cosméticos activos. Posición, escala, opacidad y color configurables. */
public class HudRenderer {
    public static int lastW = 100, lastH = 40;

    public static void init() {
        HudRenderCallback.EVENT.register((ctx, tickDelta) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!CosmeticsConfig.I.hud || mc.options.hudHidden || mc.player == null) return;
            if (mc.currentScreen instanceof HudEditorScreen) return;
            draw(ctx, mc);
        });
    }

    public static void draw(DrawContext ctx, MinecraftClient mc) {
        CosmeticsConfig c = CosmeticsConfig.I;
        TextRenderer tr = mc.textRenderer;
        String[] lines = {
                "Alas: " + (c.wings ? Cosmetics.WINGS[c.wingStyle % Cosmetics.WINGS.length] : "—"),
                "Aura: " + (c.aura ? Cosmetics.AURAS[c.auraStyle % Cosmetics.AURAS.length] : "—"),
                "Capa: " + (c.cape ? Cosmetics.CAPES[c.capeStyle % Cosmetics.CAPES.length] : "—")
        };
        boolean[] on = {c.wings, c.aura, c.cape};
        int[][] cols = {
                CosmeticsConfig.colors(c.wingP, c.wingS, c.wingRainbow),
                CosmeticsConfig.colors(c.auraP, c.auraS, c.auraRainbow),
                CosmeticsConfig.colors(c.capeP, c.capeS, c.capeRainbow)};
        int w = tr.getWidth("✦ Cosméticos") + 12;
        for (String l : lines) w = Math.max(w, tr.getWidth(l) + 30);
        int h = 16 + lines.length * 11 + 4;
        lastW = (int) (w * c.hudScale);
        lastH = (int) (h * c.hudScale);

        int a = (int) (c.hudOpacity * 255);
        int accent = 0xFF000000 | c.hudColor;

        var m = ctx.getMatrices();
        m.push();
        m.translate(c.hudX, c.hudY, 0);
        m.scale(c.hudScale, c.hudScale, 1f);
        ctx.fill(0, 0, w, h, (a << 24) | 0x0B0714);
        ctx.fill(0, 0, w, 1, accent);
        ctx.fill(0, 0, 1, h, accent);
        ctx.drawText(tr, "✦ Cosméticos", 6, 5, accent, true);
        for (int i = 0; i < lines.length; i++) {
            int y = 18 + i * 11;
            // dos cuadritos con los colores del cosmético
            ctx.fill(6, y + 1, 10, y + 8, on[i] ? (0xFF000000 | cols[i][0]) : 0xFF555555);
            ctx.fill(10, y + 1, 14, y + 8, on[i] ? (0xFF000000 | cols[i][1]) : 0xFF555555);
            ctx.drawText(tr, lines[i], 19, y, on[i] ? 0xFFFFFFFF : 0xFF888888, true);
        }
        m.pop();
    }
}
