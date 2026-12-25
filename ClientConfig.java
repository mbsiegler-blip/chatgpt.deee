package de.chatgptclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ClientConfig {
    public static final class Data {
        Map<String, Boolean> modules = new LinkedHashMap<>();
        int zoomFov = 30;
        boolean violetTheme = true;
        boolean showWaypointDistance = true;
        int hudX = 8;
        int hudY = 8;
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("chatgptclient.json");
    private static Data data = new Data();

    private ClientConfig() {}

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                try (Reader reader = Files.newBufferedReader(FILE)) {
                    Data loaded = GSON.fromJson(reader, Data.class);
                    if (loaded != null) data = loaded;
                }
            }
            if (data.modules == null) data.modules = new LinkedHashMap<>();
            for (ClientModule module : ModuleRegistry.all()) {
                Boolean enabled = data.modules.get(module.name());
                if (enabled != null) module.setEnabled(enabled);
            }
        } catch (Exception exception) {
            System.err.println("[ChatGPT Client] Config konnte nicht gelesen werden: " + exception.getMessage());
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            data.modules = new LinkedHashMap<>();
            for (ClientModule module : ModuleRegistry.all()) data.modules.put(module.name(), module.enabled());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(data, writer);
            }
        } catch (Exception exception) {
            System.err.println("[ChatGPT Client] Config konnte nicht gespeichert werden: " + exception.getMessage());
        }
    }

    public static int zoomFov() { return Math.max(10, Math.min(70, data.zoomFov)); }
    public static void setZoomFov(int fov) { data.zoomFov = Math.max(10, Math.min(70, fov)); save(); }
    public static boolean violetTheme() { return data.violetTheme; }
    public static void setVioletTheme(boolean value) { data.violetTheme = value; save(); }
    public static boolean showWaypointDistance() { return data.showWaypointDistance; }
    public static void setShowWaypointDistance(boolean value) { data.showWaypointDistance = value; save(); }
    public static int hudX() { return Math.max(0, data.hudX); }
    public static int hudY() { return Math.max(0, data.hudY); }
    public static void setHudPosition(int x, int y) {
        data.hudX = Math.max(0, x);
        data.hudY = Math.max(0, y);
        save();
    }
}
