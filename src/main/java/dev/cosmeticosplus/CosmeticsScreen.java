package dev.cosmeticosplus;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import org.joml.Quaternionf;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** Menú principal (tecla K): pestañas Alas / Auras / Capas / HUD + vista previa del jugador (arrastra para girar). */
public class CosmeticsScreen extends Screen {
    private static final String[] TABS = {"Alas", "Auras", "Capas", "HUD"};
    private static final int CW = 100, ROW = 22, CY = 60;
    private static int tab = 0;
    private static float previewYaw = 150f;

    private final Screen parent;
    private int cx, idx;

    public CosmeticsScreen(Screen parent) {
        super(Text.literal("Cosméticos+"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        CosmeticsConfig c = CosmeticsConfig.I;
        cx = width / 2 - 175;
        idx = 0;

        for (int i = 0; i < TABS.length; i++) {
            final int t = i;
            ButtonWidget tb = ButtonWidget.builder(Text.literal(TABS[i]), b -> { tab = t; clearAndInit(); })
                    .dimensions(cx + i * 52, 30, 50, 20).build();
            tb.active = i != tab;
            addDrawableChild(tb);
        }

        switch (tab) {
            case 0 -> {
                toggle("Alas", () -> c.wings, v -> c.wings = v);
                cycle("Estilo", Cosmetics.WINGS, () -> c.wingStyle, v -> {
                    c.wingStyle = v; c.wingP = Cosmetics.WING_COLORS[v][0]; c.wingS = Cosmetics.WING_COLORS[v][1]; c.wingRainbow = false;
                    clearAndInit();
                });
                colorBtn("Color 1", () -> c.wingP, v -> c.wingP = v);
                colorBtn("Color 2", () -> c.wingS, v -> c.wingS = v);
                toggle("Arcoíris", () -> c.wingRainbow, v -> c.wingRainbow = v);
                slider("Escala", 0.5f, 2f, () -> c.wingScale, v -> c.wingScale = v);
                slider("Aleteo", 0.2f, 3f, () -> c.wingSpeed, v -> c.wingSpeed = v);
            }
            case 1 -> {
                toggle("Aura", () -> c.aura, v -> c.aura = v);
                cycle("Estilo", Cosmetics.AURAS, () -> c.auraStyle, v -> {
                    c.auraStyle = v; c.auraP = Cosmetics.AURA_COLORS[v][0]; c.auraS = Cosmetics.AURA_COLORS[v][1]; c.auraRainbow = false;
                    clearAndInit();
                });
                colorBtn("Color 1", () -> c.auraP, v -> c.auraP = v);
                colorBtn("Color 2", () -> c.auraS, v -> c.auraS = v);
                toggle("Arcoíris", () -> c.auraRainbow, v -> c.auraRainbow = v);
                slider("Densidad", 0.5f, 4f, () -> c.auraDensity, v -> c.auraDensity = v);
            }
            case 2 -> {
                toggle("Capa", () -> c.cape, v -> c.cape = v);
                cycle("Estilo", Cosmetics.CAPES, () -> c.capeStyle, v -> {
                    c.capeStyle = v; c.capeP = Cosmetics.CAPE_COLORS[v][0]; c.capeS = Cosmetics.CAPE_COLORS[v][1]; c.capeRainbow = false;
                    clearAndInit();
                });
                colorBtn("Color 1", () -> c.capeP, v -> c.capeP = v);
                colorBtn("Color 2", () -> c.capeS, v -> c.capeS = v);
                toggle("Arcoíris", () -> c.capeRainbow, v -> c.capeRainbow = v);
                slider("Velocidad", 0.2f, 4f, () -> c.capeSpeed, v -> c.capeSpeed = v);
            }
            default -> {
                toggle("HUD", () -> c.hud, v -> c.hud = v);
                colorBtn("Color", () -> c.hudColor, v -> c.hudColor = v);
                slider("Escala", 0.5f, 3f, () -> c.hudScale, v -> c.hudScale = v);
                slider("Opacidad", 0.1f, 1f, () -> c.hudOpacity, v -> c.hudOpacity = v);
                addDrawableChild(ButtonWidget.builder(Text.literal("Editar posición"),
                        b -> client.setScreen(new HudEditorScreen(this))).dimensions(sx(), sy(), CW, 20).build());
                idx++;
            }
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Listo"), b -> close())
                .dimensions(width / 2 - 60, height - 28, 120, 20).build());
    }

    private int sx() { return cx + (idx % 2) * (CW + 6); }
    private int sy() { return CY + (idx / 2) * ROW; }

    private void toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean() ? "ON" : "OFF"), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(label(name, get.getAsBoolean() ? "ON" : "OFF"));
        }).dimensions(sx(), sy(), CW, 20).build());
        idx++;
    }

    private void cycle(String name, String[] opts, IntSupplier get, IntConsumer set) {
        addDrawableChild(ButtonWidget.builder(label(name, opts[get.getAsInt() % opts.length]), b -> {
            set.accept((get.getAsInt() + 1) % opts.length);
            b.setMessage(label(name, opts[get.getAsInt() % opts.length]));
        }).dimensions(sx(), sy(), CW, 20).build());
        idx++;
    }

    private void colorBtn(String name, IntSupplier get, IntConsumer set) {
        Text t = Text.literal(name + " ").append(Text.literal("■■").styled(st -> st.withColor(get.getAsInt())));
        addDrawableChild(ButtonWidget.builder(t, b -> client.setScreen(new ColorPickerScreen(this, get.getAsInt(), set)))
                .dimensions(sx(), sy(), CW, 20).build());
        idx++;
    }

    private void slider(String name, float min, float max, Supplier<Float> get, Consumer<Float> set) {
        addDrawableChild(new FloatSlider(sx(), sy(), CW, name, min, max, get.get(), set));
        idx++;
    }

    private static Text label(String n, String v) { return Text.literal(n + ": " + v); }

    // ---------- vista previa ----------
    private int previewX() { return width / 2 + 110; }
    private int previewY() { return Math.min(height - 40, 185); }

    private void drawPreview(DrawContext ctx) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        float ob = p.bodyYaw, opb = p.prevBodyYaw, oy = p.getYaw(), opy = p.prevYaw, op = p.getPitch(), oh = p.headYaw, oph = p.prevHeadYaw;
        float yaw = 180f + previewYaw;
        p.bodyYaw = yaw; p.prevBodyYaw = yaw;
        p.setYaw(yaw); p.prevYaw = yaw;
        p.setPitch(0f);
        p.headYaw = yaw; p.prevHeadYaw = yaw;

        Quaternionf q = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf q2 = new Quaternionf().rotateX(-0.12f);
        q.mul(q2);
        InventoryScreen.drawEntity(ctx, previewX(), previewY(), 42, q, q2, p);

        p.bodyYaw = ob; p.prevBodyYaw = opb;
        p.setYaw(oy); p.prevYaw = opy;
        p.setPitch(op);
        p.headYaw = oh; p.prevHeadYaw = oph;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx);
        ctx.drawCenteredTextWithShadow(textRenderer, "✦ Cosméticos+ ✦", width / 2, 12, 0xC77DFF);
        super.render(ctx, mx, my, delta);
        drawPreview(ctx);
        ctx.drawCenteredTextWithShadow(textRenderer, "Arrastra para girar", previewX(), previewY() + 8, 0xAAAAAA);
    }

    private boolean inPreview(double mx, double my) {
        return mx >= previewX() - 50 && mx <= previewX() + 50 && my >= previewY() - 95 && my <= previewY() + 5;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (inPreview(mx, my)) {
            previewYaw = (previewYaw + (float) dx * 1.5f) % 360f;
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public void close() {
        CosmeticsConfig.save();
        client.setScreen(parent);
    }
}
