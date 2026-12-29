package pl.zlxzzy.visuals;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    public static final String[] GROUPS = {"PvP i postać", "Świat i walka", "Otoczenie", "Kamera i GUI", "Kosmetyka"};

    public static Module particles, hit, critical, screen, fire, fov, hud, crosshair, trail, footsteps;

    private static Module planned(Item icon, String name, String description) {
        int n = ALL.size() + 1;
        Module m = new Module(n, "m" + n, name, icon, false, description);
        ALL.add(m);
        return m;
    }

    private static Module ready(Item icon, String id, String name, String description, Setting... settings) {
        Module m = new Module(ALL.size() + 1, id, name, icon, true, description).with(settings);
        ALL.add(m);
        return m;
    }

    private static Setting color(int def) {
        return Setting.choice("color", "Kolor", def, Module.COLORS);
    }

    static {
        planned(Items.END_CRYSTAL, "Crystal Visuals", "Kolory, tekstury, obrót i glow kryształów.");
        planned(Items.PLAYER_HEAD, "Player Animations", "Płynne animacje gracza.");
        particles = ready(Items.NETHER_STAR, "particles", "Particle Effects", "Particle wokół gracza i przy chodzeniu.",
                Setting.choice("shape", "Kształt", 0, "Iskry", "Gwiazdki", "Serca", "Nuty"), color(0),
                Setting.slider("amount", "Ilość", 1, 10, 2), Setting.slider("size", "Rozmiar iskier", 0.5, 3, 1),
                Setting.toggle("aura", "Wokół gracza", true), Setting.toggle("walk", "Przy chodzeniu", true));
        planned(Items.DIAMOND_SWORD, "PvP Visuals", "Zestaw efektów PvP (crosshair i hit effects są osobno).");
        planned(Items.IRON_SWORD, "Combat Visuals", "Animacje ataku i blokowania.");
        planned(Items.LEATHER_BOOTS, "Movement Visuals", "Animacje ruchu i kamery.");
        planned(Items.NETHERITE_SWORD, "Sword Visuals", "Tekstury, modele i glow mieczy.");
        planned(Items.DIAMOND_CHESTPLATE, "Armor Visuals", "Kolory i efekty zbroi.");
        planned(Items.TRIDENT, "Weapon Visuals", "Modele i animacje broni.");
        planned(Items.APPLE, "Item Visuals", "Modele, rozmiar i glow przedmiotów.");

        planned(Items.GRASS_BLOCK, "Block Visuals", "Tekstury i obramowania bloków.");
        planned(Items.ARMOR_STAND, "Entity Visuals", "Obramowania widocznych encji.");
        planned(Items.ZOMBIE_HEAD, "Mob Animations", "Płynne animacje mobów.");
        planned(Items.TNT, "Explosion Effects", "Kolorowe eksplozje.");
        hit = ready(Items.ARROW, "hit", "Hit Effects", "Particle i hit marker po uderzeniu.", color(3),
                Setting.slider("amount", "Ilość particli", 0, 30, 10), Setting.slider("size", "Rozmiar", 0.5, 3, 1),
                Setting.toggle("marker", "Hit marker", true));
        planned(Items.REDSTONE, "Damage Effects", "Liczby i wskaźniki obrażeń.");
        critical = ready(Items.GOLDEN_SWORD, "critical", "Critical Effects", "Dodatkowe particle przy trafieniu krytycznym.",
                Setting.choice("shape", "Particle", 0, "Critical", "Magiczne", "Gwiazdki"),
                Setting.slider("amount", "Ilość", 1, 40, 12));
        planned(Items.POTION, "Potion Effects", "Kolory particle mikstur.");
        planned(Items.ENCHANTED_BOOK, "Enchantment Effects", "Kolor glintu.");
        planned(Items.TOTEM_OF_UNDYING, "Totem Visuals", "Wygląd i aktywacja totemu.");

        planned(Items.ENDER_PEARL, "Pearl Visuals", "Efekty pereł.");
        planned(Items.BOW, "Bow Visuals", "Animacje i efekty łuku.");
        planned(Items.SHIELD, "Shield Visuals", "Wygląd tarczy.");
        fire = ready(Items.BLAZE_POWDER, "fire", "Fire Visuals", "Mniejszy ogień na ekranie.",
                Setting.slider("lower", "Obniżenie ognia", 0, 0.6, 0.3));
        planned(Items.WATER_BUCKET, "Water Visuals", "Kolor i animacja wody.");
        planned(Items.ELYTRA, "Sky Visuals", "Własne niebo.");
        planned(Items.SNOWBALL, "Weather Visuals", "Deszcz, śnieg, burze.");
        planned(Items.GLOWSTONE, "Lighting Effects", "Bloom i kolorowe światło.");
        planned(Items.COAL, "Shadow Effects", "Cienie.");
        planned(Items.GLOWSTONE_DUST, "Glow Effects", "Glow graczy, bloków i przedmiotów.");

        planned(Items.SPYGLASS, "Camera Effects", "Smooth camera i kołysanie.");
        fov = ready(Items.ENDER_EYE, "fov", "FOV Effects", "Dodatkowe FOV przy sprincie i skoku.",
                Setting.slider("sprint", "Sprint FOV", -10, 20, 6), Setting.slider("jump", "Jump FOV", -10, 20, 4),
                Setting.slider("smooth", "Płynność", 0.05, 1, 0.25));
        screen = ready(Items.GLASS, "screen", "Screen Effects", "Vignette, nakładka koloru i hit flash.", color(0),
                Setting.slider("vignette", "Vignette", 0, 1, 0.4), Setting.slider("overlay", "Nakładka", 0, 0.3, 0),
                Setting.slider("flash", "Hit flash", 0, 0.6, 0.25));
        planned(Items.FEATHER, "Motion Blur", "Rozmycie ruchu.");
        planned(Items.PAINTING, "GUI Visuals", "Wygląd menu gry.");
        hud = ready(Items.CLOCK, "hud", "HUD Visuals", "FPS, CPS, ping, koordynaty, zbroja i efekty.", color(0),
                Setting.toggle("fps", "FPS", true), Setting.toggle("cps", "CPS", true), Setting.toggle("ping", "Ping", true),
                Setting.toggle("coords", "Koordynaty", true), Setting.toggle("armor", "Zbroja", true),
                Setting.toggle("potions", "Efekty mikstur", true),
                Setting.slider("x", "Pozycja X (%)", 0, 90, 1), Setting.slider("y", "Pozycja Y (%)", 0, 80, 2));
        crosshair = ready(Items.TARGET, "crosshair", "Crosshair Visuals", "Własny celownik.",
                Setting.choice("style", "Styl", 0, "Krzyżyk", "Kropka", "Krzyżyk + kropka"), color(0),
                Setting.slider("size", "Długość", 2, 15, 5), Setting.slider("thick", "Grubość", 1, 4, 1),
                Setting.slider("gap", "Przerwa", 0, 8, 2), Setting.toggle("dynamic", "Dynamiczny", true));
        planned(Items.CHEST, "Inventory Visuals", "Wygląd ekwipunku.");
        planned(Items.WRITABLE_BOOK, "Chat Visuals", "Wygląd czatu.");
        planned(Items.NAME_TAG, "NameTag Visuals", "Nametagi.");

        planned(Items.RED_BANNER, "Cape Visuals", "Peleryny.");
        planned(Items.LEATHER_CHESTPLATE, "Skin Visuals", "Podgląd skinów.");
        planned(Items.PHANTOM_MEMBRANE, "Wings Visuals", "Kosmetyczne skrzydła.");
        trail = ready(Items.FIREWORK_ROCKET, "trail", "Trail Effects", "Kolorowy ślad za graczem.", color(5),
                Setting.slider("amount", "Gęstość", 1, 8, 3), Setting.slider("size", "Rozmiar", 0.5, 3, 1),
                Setting.slider("height", "Wysokość", 0, 1.8, 0.6));
        footsteps = ready(Items.IRON_BOOTS, "footsteps", "Footstep Effects", "Particle pod nogami.",
                Setting.choice("shape", "Particle", 0, "Iskry", "Dym", "Gwiazdki", "Zależne od bloku"), color(1),
                Setting.slider("amount", "Intensywność", 1, 10, 3));
        planned(Items.NOTE_BLOCK, "Sound Visualizers", "Wizualizacja dźwięków.");
        planned(Items.COMPASS, "Animation Transitions", "Przejścia i animacje GUI.");
        planned(Items.ITEM_FRAME, "Texture Visuals", "Paczki tekstur i kolory.");
        planned(Items.PRISMARINE_CRYSTALS, "Shader Effects", "Bloom i color grading.");
        planned(Items.OAK_LEAVES, "World Visuals", "Kolory świata i atmosfera.");
    }

    private Modules() {}
}
