package pets;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.DoubleConsumer;

/** Меню по центру экрана. Фон не размывается, поэтому питомец виден сразу. */
public class PetScreen extends Screen {
    private static final int W = 300, H = 220;
    private static final int[] PALETTE = {
        0xF4F1EA, 0x2B2B2B, 0x8D857C, 0x8B5A2B, 0xE8923A, 0xF2D03B,
        0xD83B3B, 0xF2A0A6, 0x9B59D0, 0x3B7DD8, 0x3BC7D8, 0x4FA64F
    };
    private static final String[] CHANNELS = {"Красный", "Зелёный", "Синий"};

    private int left, top;

    public PetScreen() {
        super(Text.literal("Pets"));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;

        PetType[] types = PetType.values();
        for (int i = 0; i < types.length; i++) {
            PetType t = types[i];
            String label = (t == Config.pet ? "▶ " : "") + t.title;
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                Config.pet = t;
                clearAndInit();
            }).dimensions(left + 10, top + 28 + i * 22, 110, 20).build());
        }

        for (int i = 0; i < PALETTE.length; i++) {
            int rgb = PALETTE[i];
            addDrawableChild(ButtonWidget.builder(
                Text.literal("■").styled(s -> s.withColor(rgb)), b -> {
                    Config.setColor(Config.pet, rgb);
                    clearAndInit();
                }).dimensions(left + 135 + (i % 6) * 26, top + 42 + (i / 6) * 22, 24, 20).build());
        }

        for (int i = 0; i < 3; i++) {
            int shift = 16 - i * 8;
            String name = CHANNELS[i];
            addDrawableChild(new Slider(left + 135, top + 92 + i * 22, name,
                ((Config.color(Config.pet) >> shift) & 255) / 255.0,
                v -> {
                    int c = Config.color(Config.pet) & ~(255 << shift);
                    Config.setColor(Config.pet, c | ((int) Math.round(v * 255) << shift));
                },
                v -> name + ": " + Math.round(v * 255)));
        }

        addDrawableChild(new Slider(left + 135, top + 162, "Размер",
            (Config.size - 0.4) / 0.6,
            v -> Config.size = (float) (0.4 + v * 0.6),
            v -> "Размер: " + Math.round((0.4 + v * 0.6) * 100) + "%"));

        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
            .dimensions(left + 135, top + 188, 154, 20).build());
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFFF2B84B); // рамка
        ctx.fill(left, top, left + W, top + H, 0xF01B1D2A);
        ctx.fill(left, top, left + W, top + 22, 0xFF2C2F45);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "🐾 Мои питомцы", left + W / 2, top + 7, 0xFFFFD27A);
        ctx.drawTextWithShadow(textRenderer, "Цвет питомца", left + 135, top + 30, 0xFFFFFFFF);
        ctx.fill(left + 270, top + 28, left + 289, top + 39, 0xFF000000 | Config.color(Config.pet));
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static final class Slider extends SliderWidget {
        private final DoubleConsumer apply;
        private final java.util.function.DoubleFunction<String> label;

        Slider(int x, int y, String name, double value, DoubleConsumer apply,
               java.util.function.DoubleFunction<String> label) {
            super(x, y, 154, 20, Text.literal(name), value);
            this.apply = apply;
            this.label = label;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(label.apply(value)));
        }

        @Override
        protected void applyValue() {
            apply.accept(value);
        }
    }
}
