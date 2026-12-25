package de.chatgptclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class ChatGPTClient implements ClientModInitializer {
    public static final String MOD_ID = "chatgptclient";
    private static KeyMapping openGuiKey;
    private static KeyMapping zoomKey;
    private static KeyMapping waypointKey;
    private static double previousGamma = 1.0;
    private static boolean gammaWasChanged;
    private static int originalFov = 70;
    private static boolean zoomWasApplied;

    @Override
    public void onInitializeClient() {
        ModuleRegistry.registerDefaults();
        ClientConfig.load();
        WaypointStore.load();
        ClientHud.register();

        openGuiKey = registerKey("key.chatgptclient.open_gui", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoomKey = registerKey("key.chatgptclient.zoom", GLFW.GLFW_KEY_C);
        waypointKey = registerKey("key.chatgptclient.add_waypoint", GLFW.GLFW_KEY_B);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && !zoomWasApplied) {
                originalFov = client.options.fov().get();
            }
            while (openGuiKey.consumeClick()) client.setScreen(new ClientClickScreen());

            if (client.player != null && waypointKey.consumeClick() && ModuleRegistry.isEnabled("Waypoints")) {
                WaypointStore.add("Waypoint " + (WaypointStore.all().size() + 1),
                        client.player.getX(), client.player.getY(), client.player.getZ(),
                        client.player.level().dimension().location().toString());
                notify("Wegpunkt gespeichert.");
            }

            applyZoom(client);
            applyFullbright(client);

            if (client.player != null && ModuleRegistry.isEnabled("ToggleSprint")) {
                client.player.setSprinting(client.player.hasEnoughFoodToSprint());
            }
        });
    }

    private static KeyMapping registerKey(String translationKey, int key) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                translationKey, InputConstants.Type.KEYSYM, key, KeyMapping.Category.MISC));
    }

    private static void applyZoom(Minecraft client) {
        if (client.player == null) return;
        boolean active = zoomKey.isDown() && ModuleRegistry.isEnabled("Zoom");
        if (active) {
            client.options.fov().set(ClientConfig.zoomFov());
            zoomWasApplied = true;
        } else if (zoomWasApplied) {
            client.options.fov().set(originalFov);
            zoomWasApplied = false;
        }
    }

    private static void applyFullbright(Minecraft client) {
        if (client.player == null) return;
        if (ModuleRegistry.isEnabled("Fullbright")) {
            if (!gammaWasChanged) {
                previousGamma = client.options.gamma().get();
                gammaWasChanged = true;
            }
            client.options.gamma().set(16.0);
        } else if (gammaWasChanged) {
            client.options.gamma().set(previousGamma);
            gammaWasChanged = false;
        }
    }

    public static void notify(String message) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal("[ChatGPT] " + message), false);
        }
    }
}
