package me.bughatti.viewmodel;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class ViewmodelClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Profiles.load();
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Abrir Viewmodel", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_V, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                ProfilesScreen.parent = null;
                client.setScreen(new ProfilesScreen());
            }
        });
    }
}
