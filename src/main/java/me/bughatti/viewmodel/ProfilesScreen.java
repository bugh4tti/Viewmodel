package me.bughatti.viewmodel;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ProfilesScreen extends Screen {
    private static final int MAX = 6;
    static Screen parent;

    public ProfilesScreen() {
        super(Component.literal("Perfiles de Viewmodel"));
    }

    protected ProfilesScreen(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        EditBox name = new EditBox(font, 8, 24, 100, 18, Component.literal("Nombre"));
        name.setMaxLength(16);
        addRenderableWidget(name);
        addRenderableWidget(Button.builder(Component.literal("Crear"), b -> {
            if (name.getValue().isBlank() || Profiles.data.list.size() >= MAX) return;
            Profiles.data.list.add(new Profiles.Profile(name.getValue().trim()));
            Profiles.data.active = Profiles.data.list.size() - 1;
            Profiles.save();
            minecraft.setScreen(new EditScreen());
        }).bounds(112, 23, 44, 20).build());

        for (int i = 0; i < Profiles.data.list.size(); i++) {
            int index = i;
            int y = 50 + i * 22;
            String label = (i == Profiles.data.active ? "§a▶ " : "") + Profiles.data.list.get(i).name;
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                Profiles.data.active = index;
                Profiles.save();
                rebuildWidgets();
            }).bounds(8, y, 100, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Editar"), b -> {
                Profiles.data.active = index;
                minecraft.setScreen(new EditScreen());
            }).bounds(112, y, 44, 20).build());
            addRenderableWidget(Button.builder(Component.literal("§cX"), b -> {
                if (Profiles.data.list.size() <= 1) return;
                Profiles.data.list.remove(index);
                if (Profiles.data.active >= index && Profiles.data.active > 0) Profiles.data.active--;
                Profiles.save();
                rebuildWidgets();
            }).bounds(160, y, 20, 20).build());
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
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
}
