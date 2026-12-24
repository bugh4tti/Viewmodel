package me.bughatti.viewmodel;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class ViewmodelClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Profiles.load();
        KeyMapping key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "Abrir Viewmodel", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_BACKSLASH, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) client.setScreen(new ProfilesScreen());
        });
    }
}
