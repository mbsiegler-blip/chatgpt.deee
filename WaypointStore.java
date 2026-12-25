package de.chatgptclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class WaypointStore {
    public record Waypoint(String name, double x, double y, double z, String dimension) {}
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("chatgptclient-waypoints.json");
    private static final List<Waypoint> WAYPOINTS = new ArrayList<>();

    private WaypointStore() {}

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            Type type = new TypeToken<List<Waypoint>>() {}.getType();
            try (Reader reader = Files.newBufferedReader(FILE)) {
                List<Waypoint> loaded = GSON.fromJson(reader, type);
                WAYPOINTS.clear();
                if (loaded != null) WAYPOINTS.addAll(loaded);
            }
        } catch (Exception exception) {
            System.err.println("[ChatGPT Client] Wegpunkte konnten nicht geladen werden: " + exception.getMessage());
        }
    }

    public static void add(String name, double x, double y, double z, String dimension) {
        WAYPOINTS.add(new Waypoint(name, x, y, z, dimension));
        save();
    }

    public static void remove(int index) {
        if (index >= 0 && index < WAYPOINTS.size()) {
            WAYPOINTS.remove(index);
            save();
        }
    }

    public static List<Waypoint> all() { return Collections.unmodifiableList(WAYPOINTS); }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(WAYPOINTS, writer);
            }
        } catch (Exception exception) {
            System.err.println("[ChatGPT Client] Wegpunkte konnten nicht gespeichert werden: " + exception.getMessage());
        }
    }
}
