package net.muha.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_304;
import org.lwjgl.glfw.GLFW;

public final class MuhaClient implements ClientModInitializer {
    private static class_304 openMenu;

    @Override
    public void onInitializeClient() {
        MuhaModules.load();
        MuhaHudLayout.load();
        MuhaWaypoint.load();
        MuhaFriends.load();
        MuhaHud.register();
        openMenu = KeyBindingHelper.registerKeyBinding(new class_304(
                "key.muha_client.open_menu",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                class_304.class_11900.field_62556
        ));
        ClientLifecycleEvents.CLIENT_STOPPING.register(MuhaModules::restoreTemporarySettings);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MuhaModules.tick(client);
            MuhaHudLayout.tick(client);
            while (openMenu.method_1436()) {
                if (client.field_1755 == null) client.method_1507(new MuhaMenuScreen());
            }
        });
    }
}