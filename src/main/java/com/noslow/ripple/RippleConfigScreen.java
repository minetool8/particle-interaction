package com.noslow.ripple;

import java.util.Locale;
import java.util.function.DoubleConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class RippleConfigScreen extends Screen {
    private static final String KEY = "screen.ripple.config.";
    private final Screen parent;

    public RippleConfigScreen(Screen parent) {
        super(Component.translatable(KEY + "title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 4;
        RippleConfig c = RippleConfig.current;
        addRenderableWidget(Button.builder(
                Component.translatable(KEY + (c.enabled() ? "enabled" : "disabled")),
                b -> update(c.radius(), c.strength(), !c.enabled(), c.blockBreaking(), c.crit()))
                .bounds(x, y, 200, 20).build());
        addRenderableWidget(new Slider(x, y + 24, "radius", .75, 16, c.radius(), v -> {
            RippleConfig n = RippleConfig.current;
            RippleConfig.save(new RippleConfig(v, n.strength(), n.enabled(), n.blockBreaking(), n.crit()));
        }));
        addRenderableWidget(new Slider(x, y + 48, "strength", .25, 10, c.strength(), v -> {
            RippleConfig n = RippleConfig.current;
            RippleConfig.save(new RippleConfig(n.radius(), v, n.enabled(), n.blockBreaking(), n.crit()));
        }));
        addRenderableWidget(toggle(x, y + 72, "block_breaking", c.blockBreaking(), () -> {
            RippleConfig n = RippleConfig.current;
            update(n.radius(), n.strength(), n.enabled(), !n.blockBreaking(), n.crit());
        }));
        addRenderableWidget(toggle(x, y + 96, "crit_particles", c.crit(), () -> {
            RippleConfig n = RippleConfig.current;
            update(n.radius(), n.strength(), n.enabled(), n.blockBreaking(), !n.crit());
        }));
        addRenderableWidget(Button.builder(Component.translatable(KEY + "reset"), b -> {
            RippleConfig.save(RippleConfig.DEFAULTS);
            rebuildWidgets();
        }).bounds(x, y + 124, 98, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(x + 102, y + 124, 98, 20).build());
    }

    private void update(double radius, double strength, boolean enabled, boolean blocks, boolean crit) {
        RippleConfig.save(new RippleConfig(radius, strength, enabled, blocks, crit));
        rebuildWidgets();
    }

    private Button toggle(int x, int y, String name, boolean on, Runnable action) {
        Component state = Component.translatable(KEY + (on ? "on" : "off"));
        return Button.builder(Component.translatable(KEY + name, state), b -> action.run())
                .bounds(x, y, 200, 20).build();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float tick) {
        super.render(g, mouseX, mouseY, tick);
        g.drawCenteredString(font, title, width / 2, height / 4 - 24, 0xFFFFFF);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    private static final class Slider extends AbstractSliderButton {
        private final String name;
        private final double min, max;
        private final DoubleConsumer setter;

        Slider(int x, int y, String name, double min, double max, double start, DoubleConsumer setter) {
            super(x, y, 200, 20, Component.empty(), (start - min) / (max - min));
            this.name = name; this.min = min; this.max = max; this.setter = setter;
            updateMessage();
        }

        private double real() { return min + value * (max - min); }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable(KEY + name, String.format(Locale.ROOT, "%.2f", real())));
        }

        @Override
        protected void applyValue() { setter.accept(real()); }
    }
}
