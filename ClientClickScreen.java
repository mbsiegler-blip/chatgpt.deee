package de.chatgptclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ClientClickScreen extends Screen {
    private int scroll;
    private String category = "All";
    private String selectedModule = "";
    private String search = "";
    private int selectedWaypoint = -1;

    public ClientClickScreen() { super(Component.literal("ChatGPT Client Ultimate")); }

    private List<ClientModule> visibleModules() {
        List<ClientModule> result = new ArrayList<>();
        for (ClientModule module : ModuleRegistry.all()) {
            if (!category.equals("All") && !module.category().equals(category)) continue;
            if (!search.isBlank() && !module.name().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))
                    && !module.description().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))) continue;
            result.add(module);
        }
        return result;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        int left = this.width / 2 - 205;
        int top = 24;
        boolean violet = ClientConfig.violetTheme();
        int panel = violet ? 0xEF171824 : 0xEF1B2022;
        int header = violet ? 0xFF292342 : 0xFF24403A;
        int accent = violet ? 0xFFBBA6FF : 0xFF8FE0B9;

        graphics.fill(left - 2, top - 2, left + 412, this.height - 22, panel);
        graphics.fill(left - 2, top - 2, left + 412, top + 28, header);
        graphics.drawString(this.font, "CHATGPT CLIENT ULTIMATE  v0.5", left + 10, top + 7, accent);
        graphics.drawString(this.font, "Suche: " + (search.isBlank() ? "tippen..." : search)
                        + "   |   T Theme   F/G Zoom   F2/F3 Profil 1   F4/F5 Profil 2",
                left + 10, top + 35, 0xFFB8B8C8);

        int catX = left + 10;
        int catY = top + 53;
        String[] categories = {"All", "Movement", "Utility", "Render", "HUD", "Player"};
        for (String cat : categories) {
            boolean active = category.equals(cat);
            graphics.fill(catX - 3, catY - 3, catX + this.font.width(cat) + 7, catY + 13,
                    active ? header : 0xFF252838);
            graphics.drawString(this.font, cat, catX, catY, active ? accent : 0xFFD0D0DC);
            catX += this.font.width(cat) + 18;
        }

        int listLeft = left + 10;
        int listTop = top + 78;
        int y = listTop;
        List<ClientModule> modules = visibleModules();
        for (int i = scroll; i < modules.size(); i++) {
            ClientModule module = modules.get(i);
            if (y > this.height - 95) break;
            boolean hovered = mouseX >= listLeft && mouseX <= left + 205 && mouseY >= y - 3 && mouseY <= y + 20;
            graphics.fill(listLeft, y - 3, left + 205, y + 20, hovered ? 0xFF3A3D56 : 0xFF252838);
            graphics.drawString(this.font, module.name(), listLeft + 7, y + 3, 0xFFFFFFFF);
            graphics.drawString(this.font, module.enabled() ? "ON" : "OFF", left + 174, y + 3,
                    module.enabled() ? 0xFF79E0B0 : 0xFF888B9B);
            if (module.name().equals(selectedModule)) graphics.fill(listLeft, y + 19, left + 205, y + 20, accent);
            y += 26;
        }
        if (modules.isEmpty()) graphics.drawString(this.font, "Keine Module gefunden.", listLeft + 5, listTop + 8, 0xFFB8B8C8);

        int detailsX = left + 222;
        graphics.drawString(this.font, "MODUL-DETAILS", detailsX, listTop, accent);
        ClientModule selected = modules.stream().filter(m -> m.name().equals(selectedModule)).findFirst().orElse(null);
        if (selected != null) {
            graphics.drawString(this.font, selected.name() + (selected.enabled() ? "  [ON]" : "  [OFF]"),
                    detailsX, listTop + 18, 0xFFFFFFFF);
            graphics.drawWordWrap(this.font, Component.literal(selected.description()), detailsX,
                    listTop + 33, 176, 0xFFD0D0DC);
            graphics.drawString(this.font, "Kategorie: " + selected.category(), detailsX, listTop + 76, 0xFFAAAFC5);
        } else {
            graphics.drawWordWrap(this.font, Component.literal("Wähle links ein Modul aus. Suche: Buchstaben tippen, Rücktaste löscht."),
                    detailsX, listTop + 18, 176, 0xFFD0D0DC);
        }

        int waypointY = listTop + 108;
        graphics.drawString(this.font, "WEGPUNKTE (" + WaypointStore.all().size() + ")  [Entf: löschen]", detailsX, waypointY, accent);
        int shown = 0;
        for (int i = 0; i < WaypointStore.all().size() && shown < 5; i++) {
            WaypointStore.Waypoint w = WaypointStore.all().get(i);
            if (shown++ >= 5) break;
            waypointY += 13;
            boolean active = i == selectedWaypoint;
            if (active) graphics.fill(detailsX - 2, waypointY - 2, left + 402, waypointY + 10, 0xFF34364C);
            graphics.drawString(this.font, w.name() + "  " + (int)w.x() + " " + (int)w.y() + " " + (int)w.z(),
                    detailsX, waypointY, active ? accent : 0xFFD0D0DC);
        }
        waypointY += 17;
        graphics.drawString(this.font, "Zoom-FOV: " + ClientConfig.zoomFov(), detailsX, waypointY, 0xFFAAAFC5);
        waypointY += 14;
        graphics.drawString(this.font, "HUD X/Y: " + ClientConfig.hudX() + "/" + ClientConfig.hudY(), detailsX, waypointY, 0xFFAAAFC5);
        waypointY += 14;
        graphics.drawString(this.font, "Pfeiltasten: HUD bewegen | F8: HUD zurücksetzen", detailsX, waypointY, 0xFFAAAFC5);

        graphics.drawString(this.font, "B: Wegpunkt speichern  |  Klick: Modul umschalten  |  ESC: Schließen",
                left + 10, this.height - 39, 0xFFB8B8C8);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int left = this.width / 2 - 205;
            int catX = left + 10;
            int catY = 77;
            for (String cat : new String[]{"All", "Movement", "Utility", "Render", "HUD", "Player"}) {
                int width = this.font.width(cat) + 10;
                if (mouseX >= catX - 3 && mouseX <= catX + width && mouseY >= catY - 3 && mouseY <= catY + 13) {
                    category = cat;
                    scroll = 0;
                    return true;
                }
                catX += this.font.width(cat) + 18;
            }

            int listLeft = left + 10;
            int y = 102;
            List<ClientModule> modules = visibleModules();
            for (int i = scroll; i < modules.size(); i++) {
                ClientModule module = modules.get(i);
                if (mouseX >= listLeft && mouseX <= left + 205 && mouseY >= y - 3 && mouseY <= y + 20) {
                    selectedModule = module.name();
                    module.toggle();
                    ClientConfig.save();
                    ChatGPTClient.notify(module.name() + (module.enabled() ? " aktiviert" : " deaktiviert"));
                    return true;
                }
                y += 26;
                if (y > this.height - 95) break;
            }

            int detailsX = left + 222;
            int waypointY = 102 + 108;
            for (int i = 0; i < WaypointStore.all().size() && i < 5; i++) {
                waypointY += 13;
                if (mouseX >= detailsX - 2 && mouseX <= left + 402
                        && mouseY >= waypointY - 2 && mouseY <= waypointY + 10) {
                    selectedWaypoint = i;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_F2) { ProfileStore.save("default"); return true; }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_F3) {
            if (!ProfileStore.load("default")) ChatGPTClient.notify("Profil default existiert noch nicht.");
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_F4) { ProfileStore.save("building"); return true; }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_F5) {
            if (!ProfileStore.load("building")) ChatGPTClient.notify("Profil building existiert noch nicht.");
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_F8) { ClientConfig.setHudPosition(8, 8); return true; }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_DELETE && selectedWaypoint >= 0) {
            WaypointStore.remove(selectedWaypoint);
            selectedWaypoint = -1;
            ChatGPTClient.notify("Wegpunkt gelöscht.");
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_UP) { ClientConfig.setHudPosition(ClientConfig.hudX(), ClientConfig.hudY() - 2); return true; }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN) { ClientConfig.setHudPosition(ClientConfig.hudX(), ClientConfig.hudY() + 2); return true; }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT) { ClientConfig.setHudPosition(ClientConfig.hudX() - 2, ClientConfig.hudY()); return true; }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT) { ClientConfig.setHudPosition(ClientConfig.hudX() + 2, ClientConfig.hudY()); return true; }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1); scroll = 0; return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) return super.keyPressed(keyCode, scanCode, modifiers);
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_T) { ClientConfig.setVioletTheme(!ClientConfig.violetTheme()); return true; }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_F) { ClientConfig.setZoomFov(ClientConfig.zoomFov() - 5); return true; }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_G) { ClientConfig.setZoomFov(ClientConfig.zoomFov() + 5); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        if (!Character.isISOControl(character) && search.length() < 28) {
            search += character;
            scroll = 0;
            return true;
        }
        return super.charTyped(character, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int count = visibleModules().size();
        int max = Math.max(0, count - 7);
        scroll = Math.max(0, Math.min(max, scroll + (verticalAmount < 0 ? 1 : -1)));
        return true;
    }

    @Override
    public void onClose() {
        ClientConfig.save();
        WaypointStore.save();
        Minecraft.getInstance().setScreen(null);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
