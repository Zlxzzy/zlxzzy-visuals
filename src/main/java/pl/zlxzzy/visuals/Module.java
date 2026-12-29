package pl.zlxzzy.visuals;

import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.List;

public final class Module {
    public static final String[] COLORS = {"Fioletowy", "Niebieski", "Czerwony", "Różowy", "Biały", "RGB"};
    private static final int[] RGB = {0x9B5CFF, 0x3D8BFF, 0xFF4D5E, 0xFF6AC1, 0xFFFFFF};

    public final int number;
    public final String id, name, description;
    public final Item icon;
    public final boolean implemented;
    public final List<Setting> settings = new ArrayList<>();
    public boolean enabled;
    public boolean visible = true;
    /** Kod klawisza GLFW, -1 = NONE. */
    public int key = -1;

    Module(int number, String id, String name, Item icon, boolean implemented, String description) {
        this.number = number; this.id = id; this.name = name; this.icon = icon;
        this.implemented = implemented; this.description = description;
    }

    Module with(Setting... s) {
        settings.addAll(List.of(s));
        return this;
    }

    public void toggle() {
        if (implemented) enabled = !enabled;
    }

    public double get(String settingId) {
        for (Setting s : settings) if (s.id.equals(settingId)) return s.value;
        throw new IllegalArgumentException(id + ": brak ustawienia " + settingId);
    }

    public boolean on(String settingId) {
        return get(settingId) > 0.5;
    }

    public int color() {
        int c = (int) get("color");
        if (c >= RGB.length) return rainbow(0);
        return RGB[c];
    }

    public static int rainbow(float offset) {
        float hue = ((System.currentTimeMillis() % 3000) / 3000f + offset) % 1f;
        return java.awt.Color.HSBtoRGB(hue, 0.75f, 1f) & 0xFFFFFF;
    }

    public void reset() {
        enabled = false;
        visible = true;
        key = -1;
        for (Setting s : settings) s.value = s.def;
    }
}
