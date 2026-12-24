package me.bughatti.viewmodel;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

public class EditScreen extends Screen {
    private static final String[] NAMES = {"Posición X", "Posición Y", "Posición Z",
            "Rotación X", "Rotación Y", "Rotación Z", "Escala mano", "Tamaño ítem", "Velocidad golpe"};
    private static final float[] MIN = {-1, -1, -1, -180, -180, -180, 0.2f, 0.2f, 0.25f};
    private static final float[] MAX = {1, 1, 1, 180, 180, 180, 2, 3, 3};

    private static final int SPLIT = 7;
    private int page = 0;
    private int selected = 0;

    public EditScreen() {
        super(Component.literal("Editando: " + Profiles.active().name));
    }

    private int first() {
        return page == 0 ? 0 : SPLIT;
    }

    private int last() {
        return page == 0 ? SPLIT - 1 : NAMES.length - 1;
    }

    private void openPage(int p) {
        page = p;
        selected = first();
        rebuildWidgets();
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal((page == 0 ? "§a" : "") + "Mano"),
                b -> openPage(0)).bounds(8, 20, 50, 18).build());
        addRenderableWidget(Button.builder(Component.literal((page == 1 ? "§a" : "") + "Ítem y golpe"),
                b -> openPage(1)).bounds(60, 20, 86, 18).build());
        for (int i = first(); i <= last(); i++) {
            addRenderableWidget(new Slider(i, 42 + (i - first()) * 20));
        }
        addRenderableWidget(Button.builder(Component.literal("Restablecer"), b -> {
            Profiles.active().v = new float[]{0, 0, 0, 0, 0, 0, 1, 1, 1};
            rebuildWidgets();
        }).bounds(8, 184, 76, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Guardar"), b -> onClose())
                .bounds(88, 184, 58, 20).build());
    }

    // Flechas: arriba/abajo elige, izquierda/derecha cambia (Shift = más rápido)
    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) {
            selected += key == GLFW.GLFW_KEY_UP ? -1 : 1;
            if (selected < first()) selected = last();
            if (selected > last()) selected = first();
            return true;
        }
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT) {
            float step = (selected >= 3 && selected <= 5) ? 1f : 0.01f;
            if (event.hasShiftDown()) step *= 10;
            if (key == GLFW.GLFW_KEY_LEFT) step = -step;
            float[] v = Profiles.active().v;
            v[selected] = Math.max(MIN[selected], Math.min(MAX[selected], v[selected] + step));
            rebuildWidgets();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        Profiles.save();
        minecraft.setScreen(new ProfilesScreen());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.text(font, title, 8, 8, 0xFFFFFFFF);
        g.text(font, "§e>", 1, 48 + (selected - first()) * 20, 0xFFFFFFFF);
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
