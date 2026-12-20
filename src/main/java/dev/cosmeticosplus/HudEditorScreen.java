package dev.cosmeticosplus;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Arrastra el panel con el ratón, rueda = escala. ESC guarda. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private boolean dragging;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("Editar HUD"));
        this.parent = parent;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx);
        HudRenderer.draw(ctx, client);
        ctx.drawCenteredTextWithShadow(textRenderer, "Arrastra el panel · Rueda: escala · ESC: guardar", width / 2, height - 24, 0xFFFFFF);
        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        CosmeticsConfig c = CosmeticsConfig.I;
        if (mx >= c.hudX && mx <= c.hudX + HudRenderer.lastW && my >= c.hudY && my <= c.hudY + HudRenderer.lastH) {
            dragging = true;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging) {
            CosmeticsConfig c = CosmeticsConfig.I;
            c.hudX = (float) Math.max(0, Math.min(width - HudRenderer.lastW, c.hudX + dx));
            c.hudY = (float) Math.max(0, Math.min(height - HudRenderer.lastH, c.hudY + dy));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        CosmeticsConfig c = CosmeticsConfig.I;
        c.hudScale = Math.max(0.5f, Math.min(3f, c.hudScale + (float) amount * 0.1f));
        return true;
    }

    @Override
    public void close() {
        CosmeticsConfig.save();
        client.setScreen(parent);
    }
}
