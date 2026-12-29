package pl.zlxzzy.visuals;

/** Jedno ustawienie modułu: przełącznik, suwak albo lista wyboru. Wartość to zawsze liczba. */
public final class Setting {
    public enum Type { TOGGLE, SLIDER, CHOICE }

    public final String id, name;
    public final Type type;
    public final double min, max, def;
    public final String[] choices;
    public double value;

    private Setting(String id, String name, Type type, double min, double max, double def, String[] choices) {
        this.id = id; this.name = name; this.type = type;
        this.min = min; this.max = max; this.def = def; this.choices = choices;
        this.value = def;
    }

    public static Setting toggle(String id, String name, boolean def) {
        return new Setting(id, name, Type.TOGGLE, 0, 1, def ? 1 : 0, null);
    }

    public static Setting slider(String id, String name, double min, double max, double def) {
        return new Setting(id, name, Type.SLIDER, min, max, def, null);
    }

    public static Setting choice(String id, String name, int def, String... choices) {
        return new Setting(id, name, Type.CHOICE, 0, choices.length - 1, def, choices);
    }

    public void set(double v) {
        if (Double.isNaN(v)) return;
        v = Math.max(min, Math.min(max, v));
        value = type == Type.SLIDER ? Math.round(v * 100) / 100.0 : Math.round(v);
    }
}
