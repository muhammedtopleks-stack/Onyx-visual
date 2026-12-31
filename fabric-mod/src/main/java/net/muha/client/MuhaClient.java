package net.muha.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screens.ChatScreen;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class MuhaClient implements ClientModInitializer {
    private static KeyMapping openMenu;

    @Override
    public void onInitializeClient() {
        MuhaModules.load();
        MuhaMarkers.load();
        MuhaFriends.load();
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (entity instanceof Player target && MuhaFriends.isFriend(target.getName().getString())) return ActionResult.FAIL;
            return ActionResult.PASS;
        });
        MuhaHud.loadPosition();
        MuhaHud.register();
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof ChatScreen) {
                ScreenMouseEvents.beforeMouseClick(screen).register((currentScreen, context) ->
                        MuhaHud.beginDrag(context.x(), context.y(), context.button()));
                ScreenMouseEvents.beforeMouseDrag(screen).register((currentScreen, context, deltaX, deltaY) ->
                        MuhaHud.drag(deltaX, deltaY, context.button()));
                ScreenMouseEvents.beforeMouseRelease(screen).register((currentScreen, context) ->
                        MuhaHud.endDrag());
            }
        });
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
