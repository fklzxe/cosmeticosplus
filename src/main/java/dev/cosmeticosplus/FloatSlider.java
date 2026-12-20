package dev.cosmeticosplus;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

public class FloatSlider extends SliderWidget {
    private final String name; private final float min, max; private final Consumer<Float> set;

    public FloatSlider(int x, int y, int w, String name, float min, float max, float val, Consumer<Float> set) {
        super(x, y, w, 20, Text.empty(), (Math.max(min, Math.min(max, val)) - min) / (max - min));
        this.name = name; this.min = min; this.max = max; this.set = set;
        updateMessage();
    }

    @Override protected void updateMessage() {
        setMessage(Text.literal(name + ": " + String.format("%.2f", min + value * (max - min))));
    }

    @Override protected void applyValue() { set.accept(min + (float) value * (max - min)); }
}
