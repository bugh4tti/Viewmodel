package me.bughatti.viewmodel;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public class EditScreen extends Screen {
    private static final String[] NAMES = {"Posición X", "Posición Y", "Posición Z",
            "Rotación X", "Rotación Y", "Rotación Z", "Escala"};
    private static final float[] MIN = {-1, -1, -1, -180, -180, -180, 0.2f};
    private static final float[] MAX = {1, 1, 1, 180, 180, 180, 2};

    public EditScreen() {
        super(Component.literal("Editando: " + Profiles.active().name));
    }

    @Override
    protected void init() {
        for (int i = 0; i < NAMES.length; i++) addRenderableWidget(new Slider(i, 24 + i * 22));
        addRenderableWidget(Button.builder(Component.literal("Restablecer"), b -> {
            Profiles.active().v = new float[]{0, 0, 0, 0, 0, 0, 1};
            rebuildWidgets();
        }).bounds(8, 182, 68, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Guardar"), b -> onClose())
                .bounds(80, 182, 58, 20).build());
    }

    @Override
    public void onClose() {
        Profiles.save();
        minecraft.setScreen(new ProfilesScreen());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (minecraft.level == null) super.renderBackground(g, mouseX, mouseY, delta);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawString(font, title, 8, 8, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static class Slider extends AbstractSliderButton {
        private final int index;

        Slider(int index, int y) {
            super(8, y, 130, 20, Component.empty(),
                    (Profiles.active().v[index] - MIN[index]) / (MAX[index] - MIN[index]));
            this.index = index;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(NAMES[index] + ": "
                    + String.format(Locale.ROOT, "%.2f", Profiles.active().v[index])));
        }

        @Override
        protected void applyValue() {
            Profiles.active().v[index] = (float) (MIN[index] + value * (MAX[index] - MIN[index]));
        }
    }
}
