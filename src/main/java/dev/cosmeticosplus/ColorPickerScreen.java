package dev.cosmeticosplus;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.function.IntConsumer;

/** Selector de color: tono / saturación / brillo + colores rápidos (incluye negro y blanco). */
public class ColorPickerScreen extends Screen {
    private static final int[] PRESETS = {0x000000, 0xFFFFFF, 0xFF2D2D, 0xFF8A1F, 0xFFE066, 0x39D353,
            0x00E5FF, 0x2E6FD0, 0x9D4EDD, 0xFF6EC7, 0x7A4A21, 0x808080};
    private final Screen parent;
    private final IntConsumer set;
    private float h, s, v;
    private int rgb;

    public ColorPickerScreen(Screen parent, int rgb, IntConsumer set) {
        super(Text.literal("Elegir color"));
        this.parent = parent; this.set = set; this.rgb = rgb;
        float[] hsv = toHsv(rgb);
        h = hsv[0]; s = hsv[1]; v = hsv[2];
    }

    private static float[] toHsv(int rgb) {
        float r = ((rgb >> 16) & 255) / 255f, g = ((rgb >> 8) & 255) / 255f, b = (rgb & 255) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min, h;
        if (d == 0) h = 0;
        else if (max == r) h = ((g - b) / d) % 6f;
        else if (max == g) h = (b - r) / d + 2f;
        else h = (r - g) / d + 4f;
        h /= 6f;
        if (h < 0) h += 1f;
        return new float[]{h, max == 0 ? 0 : d / max, max};
    }

    private void apply() {
        rgb = MathHelper.hsvToRgb(Math.min(h, 0.9999f), s, v);
        set.accept(rgb);
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        addDrawableChild(new FloatSlider(x, 84, 200, "Tono", 0f, 1f, h, val -> { h = val; apply(); }));
        addDrawableChild(new FloatSlider(x, 108, 200, "Saturación", 0f, 1f, s, val -> { s = val; apply(); }));
        addDrawableChild(new FloatSlider(x, 132, 200, "Brillo", 0f, 1f, v, val -> { v = val; apply(); }));
        for (int i = 0; i < PRESETS.length; i++) {
            final int color = PRESETS[i];
            addDrawableChild(ButtonWidget.builder(Text.literal("■").styled(st -> st.withColor(color)), b -> {
                rgb = color;
                float[] hsv = toHsv(color);
                h = hsv[0]; s = hsv[1]; v = hsv[2];
                set.accept(rgb);
                clearAndInit();
            }).dimensions(x + i * 17, 162, 16, 18).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Listo"), b -> close())
                .dimensions(width / 2 - 50, 192, 100, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx);
        ctx.drawCenteredTextWithShadow(textRenderer, "Elegir color", width / 2, 20, 0xFFFFFF);
        int x = width / 2 - 100;
        ctx.fill(x - 1, 39, x + 201, 75, 0xFFFFFFFF);
        ctx.fill(x, 40, x + 200, 74, 0xFF000000 | rgb);
        ctx.drawCenteredTextWithShadow(textRenderer, String.format("#%06X", rgb), width / 2, 52, v > 0.6f && s < 0.5f ? 0x000000 : 0xFFFFFF);
        super.render(ctx, mx, my, delta);
    }

    @Override
    public void close() {
        CosmeticsConfig.save();
        client.setScreen(parent);
    }
}
