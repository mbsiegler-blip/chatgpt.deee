package de.chatgptclient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleRegistry {
    private static final List<ClientModule> MODULES = new ArrayList<>();
    private ModuleRegistry() {}

    public static void registerDefaults() {
        if (!MODULES.isEmpty()) return;
        add("ToggleSprint", "Movement", "Hält Sprinten automatisch aktiv, sofern möglich.", false);
        add("Zoom", "Utility", "Halte C für einen herangezoomten Blick.", false);
        add("Fullbright", "Render", "Erhöht lokal die Gamma-Helligkeit.", false);
        add("Coordinates", "HUD", "Zeigt deine Position im HUD.", true);
        add("FPS", "HUD", "Zeigt die aktuelle Bildrate im HUD.", true);
        add("ArmorHUD", "HUD", "Zeigt deinen Rüstungswert im HUD.", true);
        add("Direction", "HUD", "Zeigt die Blickrichtung.", true);
        add("WaypointDistance", "HUD", "Zeigt die Entfernung zum nächsten Wegpunkt derselben Dimension.", true);
        add("Clock", "HUD", "Zeigt die Ingame-Tageszeit.", false);
        add("Ping", "HUD", "Zeigt die gemessene Serverlatenz, sofern verfügbar.", false);
        add("Keystrokes", "HUD", "Zeigt gedrückte Bewegungstasten.", false);
        add("CrosshairInfo", "HUD", "Zeigt Fadenkreuz-/Zielblock-Informationen lokal.", false);
        add("Waypoints", "Utility", "Wegpunkte mit B speichern; dauerhaft auf Festplatte.", true);
        add("ScreenshotOrganizer", "Utility", "Vorbereitung für lokale Screenshot-Übersicht.", false);
        add("EntityESP", "Render", "Nicht implementiert; keine Spieler-/Entity-Umgehung enthalten.", false);
        add("AutoArmor", "Player", "Nicht implementiert; Inventar-Automatisierung folgt später.", false);
    }

    private static void add(String name, String category, String description, boolean enabled) {
        MODULES.add(new ClientModule(name, category, description, enabled));
    }

    public static List<ClientModule> all() { return Collections.unmodifiableList(MODULES); }
    public static boolean isEnabled(String name) {
        return MODULES.stream().anyMatch(m -> m.name().equals(name) && m.enabled());
    }
}
