package pl.zlxzzy.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final class Entry {
        boolean enabled;
        boolean visible = true;
        int key = -1;
        Map<String, Double> settings = new HashMap<>();
    }

    private static final class Data {
        float hue = 0.74f;
        int toggleAllKey = -1;
        int panicKey = -1;
        Map<String, Entry> modules = new HashMap<>();
    }

    public static float hue = 0.74f;
    public static int toggleAllKey = -1;
    public static int panicKey = -1;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("zlxzzy-visuals.json");
    }

    public static int accent() {
        return java.awt.Color.HSBtoRGB(hue, 0.64f, 1f) & 0xFFFFFF;
    }

    public static void load() {
        if (!Files.exists(file())) return;
        try {
            Data d = GSON.fromJson(Files.readString(file()), Data.class);
            if (d == null) return;
            hue = d.hue;
            toggleAllKey = d.toggleAllKey;
            panicKey = d.panicKey;
            for (Module m : Modules.ALL) {
                Entry e = d.modules.get(m.id);
                if (e == null) continue;
                m.enabled = e.enabled && m.implemented;
                m.visible = e.visible;
                m.key = e.key;
                for (Setting s : m.settings) {
                    Double v = e.settings.get(s.id);
                    if (v != null) s.set(v);
                }
            }
        } catch (IOException | RuntimeException ex) {
            System.err.println("[zlxzzy] Nie można wczytać konfiguracji: " + ex);
        }
    }

    public static void save() {
        Data d = new Data();
        d.hue = hue;
        d.toggleAllKey = toggleAllKey;
        d.panicKey = panicKey;
        for (Module m : Modules.ALL) {
            Entry e = new Entry();
            e.enabled = m.enabled;
            e.visible = m.visible;
            e.key = m.key;
            for (Setting s : m.settings) e.settings.put(s.id, s.value);
            d.modules.put(m.id, e);
        }
        try {
            Files.writeString(file(), GSON.toJson(d));
        } catch (IOException ex) {
            System.err.println("[zlxzzy] Nie można zapisać konfiguracji: " + ex);
        }
    }

    private Config() {}
}
