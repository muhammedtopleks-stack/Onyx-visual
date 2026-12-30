package net.muha.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class MuhaClient implements ClientModInitializer {
    private static KeyMapping openMenu;

    @Override
    public void onInitializeClient() {
        MuhaModules.load();
        MuhaHud.register();
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.muha_client.open_menu",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MuhaModules.tick(client);
            while (openMenu.consumeClick()) {
                if (client.screen == null) client.setScreen(new MuhaMenuScreen());
            }
        });
    }
}
