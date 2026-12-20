package dev.cosmeticosplus;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * Alas 3D de cuboides. Cada pieza usa uno de 3 tonos de la textura (P=Color 1, M=mezcla, S=Color 2).
 * Estilos: Murciélago, Dragón, Ángel, Demonio, Cristal, Mariposa, Fénix.
 */
public class WingsFeature extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private static final int P = 0, M = 1, S = 2;
    private static final ModelPart[][] CACHE = new ModelPart[7][];
    private static final RecolorTexture TEX = new RecolorTexture(new Identifier("cosmeticosplus", "wing_dynamic"), 64, 32);
    private static NativeImage SRC;
    private static boolean failed;

    public WingsFeature(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> ctx) {
        super(ctx);
    }

    // ---------- construcción del modelo ----------
    private static final class Strips {
        final ModelPartData w; final int s; int n = 0;
        Strips(ModelPartData w, int s) { this.w = w; this.s = s; }

        /** Una pieza rectangular que sale de la raíz con un ángulo (grados, negativo = hacia arriba). */
        void strip(float ang, float len, float h, float thick, int tone, float off, float z) {
            if (len <= 0.1f) return;
            float x0 = s > 0 ? off : -off - len;
            w.addChild("p" + (n++), ModelPartBuilder.create().uv(0, tone * 6)
                            .cuboid(x0, -h / 2f, -thick / 2f, len, h, thick),
                    ModelTransform.of(0, 0, z, 0, 0, s * (float) Math.toRadians(ang)));
        }

        /** Membrana festoneada entre "dedos" (lista de {ángulo, largo}). */
        void membrane(float[][] f, float scallop, float h, float thick, float tip, int base, int tipTone, float step) {
            int i = 0;
            for (float a = f[0][0]; a <= f[f.length - 1][0] + 0.01f; a += step) {
                int k = 0;
                while (k < f.length - 2 && a > f[k + 1][0]) k++;
                float t = (a - f[k][0]) / (f[k + 1][0] - f[k][0]);
                float len = f[k][1] + (f[k + 1][1] - f[k][1]) * t - (float) Math.sin(Math.PI * t) * scallop;
                float z = 0.02f * (i++ % 2);
                strip(a, len - tip, h, thick, base, 0, z);
                strip(a, tip, h, thick, tipTone, len - tip, z);
            }
        }

        void fingers(float[][] f, int tone, int tipTone) {
            for (float[] d : f) {
                strip(d[0], d[1] - 2.5f, 1.2f, 1.2f, tone, 0, 0.35f);
                strip(d[0], 2.5f, 1.2f, 1.2f, tipTone, d[1] - 2.5f, 0.35f);
            }
        }

        /** Abanico de plumas; second = segunda capa de plumas cortas detrás. */
        void feathers(float from, float to, float[] lens, float h, float thick, float tip, int base, int tipTone, boolean second) {
            int n = lens.length;
            float[] angs = new float[n];
            for (int i = 0; i < n; i++) angs[i] = from + (to - from) * i / (n - 1);
            if (second) {
                for (int i = 0; i < n - 1; i++) {
                    float a = (angs[i] + angs[i + 1]) / 2f, len = (lens[i] + lens[i + 1]) / 2f * 0.72f, tp = Math.min(tip, len / 3f);
                    strip(a, len - tp, h, thick, base, 0, -0.45f);
                    strip(a, tp, h, thick, tipTone, len - tp, -0.45f);
                }
            }
            for (int i = 0; i < n; i++) {
                float z = 0.02f * (i % 2);
                strip(angs[i], lens[i] - tip, h, thick, base, 0, z);
                strip(angs[i], tip, h, thick, tipTone, lens[i] - tip, z);
            }
        }
    }

    private static ModelPart[] model(int style) {
        if (CACHE[style] != null) return CACHE[style];
        ModelData md = new ModelData();
        ModelPartData root = md.getRoot();
        for (int s = -1; s <= 1; s += 2) {
            ModelPartData w = root.addChild(s < 0 ? "left" : "right", ModelPartBuilder.create(), ModelTransform.NONE);
            Strips b = new Strips(w, s);
            switch (style) {
                case 0 -> { // Murciélago
                    float[][] f = {{-60, 18}, {-35, 17}, {-10, 15}, {15, 12}, {38, 9}};
                    b.membrane(f, 3.2f, 3.6f, 1f, 3f, P, S, 6.5f);
                    b.fingers(f, M, S);
                }
                case 1 -> { // Dragón
                    float[][] f = {{-68, 21}, {-42, 19}, {-16, 17}, {9, 14}, {32, 10}};
                    b.membrane(f, 4.5f, 3.8f, 1f, 4f, P, S, 7f);
                    b.fingers(f, M, S);
                }
                case 2 -> { // Ángel
                    b.feathers(-55, 45, new float[]{10, 12, 14, 16, 17, 16, 13, 10}, 3.8f, 1f, 3f, S, M, true);
                    b.strip(-60, 10, 1.4f, 1.4f, P, 0, 0.3f);
                }
                case 3 -> { // Demonio
                    b.feathers(-60, 30, new float[]{19, 18, 15, 12, 9}, 2.4f, 1f, 4f, P, S, false);
                    b.strip(-65, 11, 1.4f, 1.4f, M, 0, 0.3f);
                }
                case 4 -> { // Cristal
                    b.feathers(-50, 50, new float[]{12, 14, 16, 17, 16, 14, 12, 9}, 3f, 2f, 4f, M, S, false);
                    b.strip(-55, 10, 1.4f, 1.4f, P, 0, 0.3f);
                }
                case 5 -> { // Mariposa
                    float[][] up = {{-72, 7}, {-48, 15}, {-22, 18}, {4, 13}};
                    float[][] lo = {{16, 8}, {40, 13}, {64, 9}};
                    b.membrane(up, 0f, 3.8f, 1f, 2.5f, S, P, 5f);
                    b.membrane(lo, 1.5f, 3.8f, 1f, 2.5f, S, P, 5f);
                    b.fingers(up, P, P);
                    b.fingers(lo, P, P);
                }
                default -> { // Fénix
                    b.feathers(-60, 60, new float[]{8, 11, 14, 17, 19, 17, 14, 11, 8}, 3.2f, 1f, 5f, M, S, true);
                    b.strip(-66, 12, 1.4f, 1.4f, P, 0, 0.3f);
                }
            }
        }
        ModelPart r = TexturedModelData.of(md, 64, 32).createModel();
        return CACHE[style] = new ModelPart[]{r.getChild("left"), r.getChild("right")};
    }

    // ---------- render ----------
    @Override
    public void render(MatrixStack m, VertexConsumerProvider vp, int light, AbstractClientPlayerEntity p,
                       float limbAngle, float limbDist, float tickDelta, float anim, float headYaw, float headPitch) {
        CosmeticsConfig c = CosmeticsConfig.I;
        if (!c.wings || failed || p != MinecraftClient.getInstance().player || p.isInvisible()) return;
        if (p.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) return;

        if (SRC == null) {
            SRC = RecolorTexture.load(new Identifier("cosmeticosplus", "textures/wings/wing_tones.png"));
            if (SRC == null) { failed = true; return; }
        }
        int style = MathHelper.clamp(c.wingStyle, 0, Cosmetics.WINGS.length - 1);
        ModelPart[] wings = model(style);

        boolean air = p.isFallFlying() || (!p.isOnGround() && !p.isTouchingWater());
        float speed = c.wingSpeed * (air ? 0.55f : 0.12f);
        float angle = (air ? 0.25f : 0.55f) + MathHelper.sin(anim * speed) * (air ? 0.55f : 0.12f);

        wings[0].setPivot(-1.5f, 2f, 2.2f);
        wings[1].setPivot(1.5f, 2f, 2.2f);
        wings[0].yaw = angle;
        wings[1].yaw = -angle;

        int[] col = CosmeticsConfig.colors(c.wingP, c.wingS, c.wingRainbow);
        Identifier tex = TEX.update(SRC, 0, col[0], col[1]);
        VertexConsumer vc = vp.getBuffer(RenderLayer.getEntityTranslucent(tex));

        m.push();
        getContextModel().body.rotate(m);
        m.scale(c.wingScale, c.wingScale, c.wingScale);
        for (ModelPart w : wings)
            w.render(m, vc, 0xF000F0, OverlayTexture.DEFAULT_UV, 1f, 1f, 1f, 1f);
        m.pop();
    }
}
