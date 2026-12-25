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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

public final class ProfileStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("chatgptclient-profiles");
    private static final Type PROFILE_TYPE = new TypeToken<Map<String, Boolean>>() {}.getType();

    private ProfileStore() {}

    public static void save(String name) {
        try {
            Files.createDirectories(DIR);
            Map<String, Boolean> snapshot = new LinkedHashMap<>();
            for (ClientModule module : ModuleRegistry.all()) snapshot.put(module.name(), module.enabled());
            try (Writer writer = Files.newBufferedWriter(path(name))) {
                GSON.toJson(snapshot, writer);
            }
            ChatGPTClient.notify("Profil '" + safeName(name) + "' gespeichert.");
        } catch (Exception exception) {
            ChatGPTClient.notify("Profil konnte nicht gespeichert werden: " + exception.getMessage());
        }
    }

    public static boolean load(String name) {
        Path file = path(name);
        if (!Files.exists(file)) return false;
        try (Reader reader = Files.newBufferedReader(file)) {
            Map<String, Boolean> snapshot = GSON.fromJson(reader, PROFILE_TYPE);
            if (snapshot == null) return false;
            for (ClientModule module : ModuleRegistry.all()) {
                Boolean enabled = snapshot.get(module.name());
                if (enabled != null) module.setEnabled(enabled);
            }
            ClientConfig.save();
            ChatGPTClient.notify("Profil '" + safeName(name) + "' geladen.");
            return true;
        } catch (Exception exception) {
            ChatGPTClient.notify("Profil konnte nicht geladen werden.");
            return false;
        }
    }

    public static String[] list() {
        try {
            Files.createDirectories(DIR);
            try (Stream<Path> stream = Files.list(DIR)) {
                return stream.filter(p -> p.getFileName().toString().endsWith(".json"))
                        .map(p -> p.getFileName().toString().replaceFirst("\\.json$", ""))
                        .sorted().toArray(String[]::new);
            }
        } catch (Exception ignored) {
            return new String[0];
        }
    }

    private static String safeName(String name) {
        String safe = name == null ? "default" : name.replaceAll("[^a-zA-Z0-9_-]", "_");
        return safe.isBlank() ? "default" : safe.substring(0, Math.min(40, safe.length()));
    }

    private static Path path(String name) {
        return DIR.resolve(safeName(name) + ".json");
    }
}
