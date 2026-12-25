package de.chatgptclient;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class ClientHud {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
    private ClientHud() {}

    public static void register() {
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null) return;
            int x = ClientConfig.hudX();
            int y = ClientConfig.hudY();

            if (ModuleRegistry.isEnabled("Coordinates")) {
                graphics.drawString(client.font, String.format("XYZ %.1f / %.1f / %.1f",
                        client.player.getX(), client.player.getY(), client.player.getZ()),
                        x, y, 0xFFE6E6F2, true);
                y += 12;
            }
            if (ModuleRegistry.isEnabled("FPS")) {
                graphics.drawString(client.font, "FPS " + client.getFps(), x, y, 0xFFBBA6FF, true);
                y += 12;
            }
            if (ModuleRegistry.isEnabled("Direction")) {
                Direction direction = client.player.getDirection();
                graphics.drawString(client.font, "Facing " + direction.getName().toUpperCase(),
                        x, y, 0xFF8FE0B9, true);
                y += 12;
            }
            if (ModuleRegistry.isEnabled("ArmorHUD")) {
                graphics.drawString(client.font, "Armor " + client.player.getArmorValue() + "/20",
                        x, y, 0xFFE8D6A5, true);
                y += 12;
            }
            if (ModuleRegistry.isEnabled("Clock")) {
                graphics.drawString(client.font, "Local " + LocalTime.now().format(CLOCK),
                        x, y, 0xFFD8C9FF, true);
                y += 12;
            }
            if (ModuleRegistry.isEnabled("Ping") && client.getConnection() != null
                    && client.getConnection().getPlayerInfo(client.player.getUUID()) != null) {
                int ping = client.getConnection().getPlayerInfo(client.player.getUUID()).getLatency();
                graphics.drawString(client.font, "Ping " + ping + " ms", x, y, 0xFF8FE0B9, true);
                y += 12;
            }
            if (ModuleRegistry.isEnabled("WaypointDistance") && ClientConfig.showWaypointDistance()) {
                WaypointStore.Waypoint nearest = null;
                double best = Double.MAX_VALUE;
                String dimension = client.player.level().dimension().location().toString();
                for (WaypointStore.Waypoint waypoint : WaypointStore.all()) {
                    if (!waypoint.dimension().equals(dimension)) continue;
                    double dx = waypoint.x() - client.player.getX();
                    double dy = waypoint.y() - client.player.getY();
                    double dz = waypoint.z() - client.player.getZ();
                    double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (distance < best) { best = distance; nearest = waypoint; }
                }
                if (nearest != null) {
                    graphics.drawString(client.font, String.format("%s: %.0fm", nearest.name(), best),
                            x, y, 0xFF8FE0B9, true);
                }
            }
        });
    }
}
