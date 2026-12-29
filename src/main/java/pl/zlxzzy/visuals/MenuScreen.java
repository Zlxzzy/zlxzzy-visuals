package pl.zlxzzy.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MenuScreen extends Screen {
    private static final int PW = 400, PH = 232, ROW = 22, SET_ROW = 18;
    private static final int TAB_SETTINGS = Modules.GROUPS.length;
    private static final int BIND_NONE = 0, BIND_MODULE = 1, BIND_TOGGLE_ALL = 2, BIND_PANIC = 3;

    private static int tab;
    private static boolean showHidden;

    private final List<Area> areas = new ArrayList<>();
    private String search = "";
    private Module selected;
    private int scroll, setScroll, binding = BIND_NONE;
    private Setting dragging;
    private boolean draggingHue;
    private int dragX, dragW;
    private long opened = System.currentTimeMillis(), closing;

    /** Klikalny prostokąt zarejestrowany w trakcie rysowania. */
    private record Area(int x, int y, int w, int h, Runnable action) {
        boolean has(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    public MenuScreen() {
        super(Text.literal("zlxzzy visuals"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // własne tło, bez rozmycia z vanilli
    }

    private static int solid(int rgb) {
        return 0xFF000000 | rgb;
    }

    private static void rounded(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        for (int i = 0; i < r; i++) {
            int inset = r - (int) Math.round(Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5)));
            ctx.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            ctx.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
        ctx.fill(x, y + r, x + w, y + h - r, color);
    }

    private void text(DrawContext ctx, String s, int x, int y, int color) {
        ctx.drawText(textRenderer, s, x, y, color, false);
    }

    private void button(DrawContext ctx, String label, int x, int y, int w, int color, Runnable action) {
        rounded(ctx, x, y, w, 14, 4, color);
        text(ctx, textRenderer.trimToWidth(label, w - 4), x + 4, y + 3, 0xFFFFFFFF);
        areas.add(new Area(x, y, w, 14, action));
    }

    private void toggle(DrawContext ctx, int x, int y, boolean on, Runnable action) {
        rounded(ctx, x, y, 24, 12, 6, on ? solid(Config.accent()) : 0xFF3A3350);
        rounded(ctx, on ? x + 13 : x + 1, y + 1, 10, 10, 5, 0xFFFFFFFF);
        areas.add(new Area(x, y, 24, 12, action));
    }

    private static String keyName(int key) {
        if (key < 0) return "NONE";
        return InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString();
    }

    private List<Module> filtered() {
        String q = search.toLowerCase(Locale.ROOT);
        return Modules.ALL.stream()
                .filter(m -> showHidden || m.visible)
                .filter(m -> q.isEmpty()
                        ? (m.number - 1) / 10 == tab
                        : m.name.toLowerCase(Locale.ROOT).contains(q) || m.description.toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float t = closing == 0 ? Math.min(1, (now - opened) / 180f) : Math.max(0, 1 - (now - closing) / 140f);
        if (closing != 0 && t <= 0) {
            client.setScreen(null);
            return;
        }
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        areas.clear();

        ctx.fill(0, 0, width, height, (int) (ease * 150) << 24);

        // Skalowanie, żeby panel mieścił się na małym oknie
        float fit = Math.min(1f, Math.min(width / (PW + 8f), height / (PH + 8f)));
        float scale = fit * (0.9f + 0.1f * ease);
        int mx = (int) ((mouseX - width / 2f) / scale + PW / 2f);
        int my = (int) ((mouseY - height / 2f) / scale + PH / 2f);

        ctx.getMatrices().push();
        ctx.getMatrices().translate(width / 2f, height / 2f, 0);
        ctx.getMatrices().scale(scale, scale, 1);
        ctx.getMatrices().translate(-PW / 2f, -PH / 2f, 0);

        int accent = solid(Config.accent());
        rounded(ctx, -1, -1, PW + 2, PH + 2, 10, accent);
        rounded(ctx, 0, 0, PW, PH, 9, 0xFF0F0A1A);
        text(ctx, "zlxzzy visuals", 10, 9, accent);

        rounded(ctx, PW - 140, 5, 132, 15, 5, 0xFF1C1530);
        text(ctx, search.isEmpty() ? "Szukaj..." : textRenderer.trimToWidth(search, 116) + "_",
                PW - 134, 9, search.isEmpty() ? 0xFF776C94 : 0xFFFFFFFF);

        for (int i = 0; i <= Modules.GROUPS.length; i++) {
            int index = i, y = 28 + i * 18;
            String label = i == TAB_SETTINGS ? "Ustawienia" : Modules.GROUPS[i];
            button(ctx, label, 6, y, 80, tab == i && search.isEmpty() ? accent : 0xFF1C1530, () -> {
                tab = index;
                search = "";
                selected = null;
                scroll = 0;
            });
        }

        if (tab == TAB_SETTINGS && search.isEmpty()) {
            settingsTab(ctx);
        } else {
            moduleList(ctx, mx, my);
            details(ctx);
        }
        ctx.getMatrices().pop();
    }

    private void moduleList(DrawContext ctx, int mx, int my) {
        List<Module> list = filtered();
        int x = 92, top = 28, w = 142, view = PH - top - 6;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, list.size() * ROW - view)));
        // Nożyce działają w pikselach ekranu, więc lista jest przycinana ręcznie do pełnych wierszy
        int first = (scroll + ROW - 1) / ROW;
        for (int i = first; i < list.size() && (i - first + 1) * ROW <= view; i++) {
            Module m = list.get(i);
            int y = top + (i - first) * ROW;
            boolean hover = mx >= x && mx < x + w && my >= y && my < y + ROW - 2;
            rounded(ctx, x, y, w, ROW - 2, 5, m == selected ? 0xFF33245C : hover ? 0xFF251B42 : 0xFF1C1530);
            ctx.drawItem(new ItemStack(m.icon), x + 3, y + 2);
            text(ctx, textRenderer.trimToWidth(m.name, w - 52), x + 22, y + 6,
                    m.implemented ? 0xFFFFFFFF : 0xFF776C94);
            // przełącznik przed wierszem, bo wygrywa pierwszy trafiony obszar
            if (m.implemented) {
                toggle(ctx, x + w - 28, y + 4, m.enabled, () -> {
                    m.toggle();
                    Config.save();
                });
            }
            areas.add(new Area(x, y, w, ROW - 2, () -> {
                selected = m;
                setScroll = 0;
                binding = BIND_NONE;
            }));
        }
        if (list.isEmpty()) text(ctx, "Brak wyników", x + 4, top + 4, 0xFF776C94);
    }

    private void details(DrawContext ctx) {
        int x = 240, w = PW - x - 6;
        rounded(ctx, x, 28, w, PH - 34, 7, 0xFF171127);
        Module m = selected;
        if (m == null) {
            text(ctx, "Wybierz moduł z listy", x + 8, 36, 0xFF776C94);
            return;
        }
        text(ctx, m.name, x + 6, 33, solid(Config.accent()));
        int y = 45;
        for (var line : textRenderer.wrapLines(Text.literal(m.description), w - 12)) {
            ctx.drawText(textRenderer, line, x + 6, y, 0xFFB9AED6, false);
            y += 10;
        }
        y += 3;
        if (!m.implemented) {
            text(ctx, "Wkrótce - jeszcze nie działa.", x + 6, y, 0xFFFFC857);
            y += 14;
        }

        button(ctx, binding == BIND_MODULE ? "Naciśnij klawisz..." : "Keybind: " + keyName(m.key),
                x + 6, y, w - 12, 0xFF33245C, () -> binding = BIND_MODULE);
        y += 17;
        int half = (w - 16) / 2;
        button(ctx, "Reset", x + 6, y, half, 0xFF33245C, () -> {
            m.reset();
            Config.save();
        });
        button(ctx, m.visible ? "Ukryj" : "Pokaż", x + 10 + half, y, half, 0xFF33245C, () -> {
            m.visible = !m.visible;
            Config.save();
        });
        y += 19;

        int rows = Math.max(1, (PH - 8 - y) / SET_ROW);
        setScroll = Math.max(0, Math.min(setScroll, m.settings.size() - rows));
        for (int i = setScroll; i < m.settings.size() && i < setScroll + rows; i++) {
            Setting s = m.settings.get(i);
            switch (s.type) {
                case TOGGLE -> {
                    text(ctx, s.name, x + 6, y + 3, 0xFFFFFFFF);
                    toggle(ctx, x + w - 30, y + 1, s.value > 0.5, () -> {
                        s.set(1 - s.value);
                        Config.save();
                    });
                }
                case CHOICE -> button(ctx, s.name + ": " + s.choices[(int) s.value], x + 6, y, w - 12, 0xFF251B42, () -> {
                    s.set((s.value + 1) % s.choices.length);
                    Config.save();
                });
                case SLIDER -> {
                    int sx = x + 6, sw = w - 12;
                    text(ctx, s.name + ": " + s.value, sx, y, 0xFFFFFFFF);
                    ctx.fill(sx, y + 11, sx + sw, y + 14, 0xFF3A3350);
                    int fill = (int) (sw * (s.value - s.min) / (s.max - s.min));
                    ctx.fill(sx, y + 11, sx + fill, y + 14, solid(Config.accent()));
                    areas.add(new Area(sx, y, sw, SET_ROW - 2, () -> {
                        dragging = s;
                        dragX = sx;
                        dragW = sw;
                    }));
                }
            }
            y += SET_ROW;
        }
    }

    private void settingsTab(DrawContext ctx) {
        int x = 92, w = PW - x - 6;
        rounded(ctx, x, 28, w, PH - 34, 7, 0xFF171127);
        text(ctx, "Kolor menu", x + 8, 36, 0xFFFFFFFF);
        int sx = x + 8, sw = w - 16;
        for (int i = 0; i < sw; i++) {
            ctx.fill(sx + i, 48, sx + i + 1, 56, java.awt.Color.HSBtoRGB((float) i / sw, 0.64f, 1f));
        }
        int knob = sx + (int) (Config.hue * (sw - 2));
        ctx.fill(knob, 46, knob + 2, 58, 0xFFFFFFFF);
        areas.add(new Area(sx, 46, sw, 12, () -> {
            draggingHue = true;
            dragX = sx;
            dragW = sw;
        }));

        button(ctx, binding == BIND_TOGGLE_ALL ? "Naciśnij klawisz..." : "Toggle All Visuals: " + keyName(Config.toggleAllKey),
                sx, 66, 200, 0xFF33245C, () -> binding = BIND_TOGGLE_ALL);
        button(ctx, binding == BIND_PANIC ? "Naciśnij klawisz..." : "Panic Mode: " + keyName(Config.panicKey),
                sx, 84, 200, 0xFF33245C, () -> binding = BIND_PANIC);
        text(ctx, "Pokaż ukryte moduły", sx, 106, 0xFFFFFFFF);
        toggle(ctx, sx + 176, 104, showHidden, () -> showHidden = !showHidden);
        text(ctx, "Klawisz menu zmienisz w: Opcje > Sterowanie", sx, 126, 0xFF776C94);
        text(ctx, "ESC podczas przypisywania anuluje,", sx, 140, 0xFF776C94);
        text(ctx, "DELETE usuwa bind.", sx, 151, 0xFF776C94);
    }

    private double panelX(double mouseX) {
        float fit = Math.min(1f, Math.min(width / (PW + 8f), height / (PH + 8f)));
        return (mouseX - width / 2.0) / fit + PW / 2.0;
    }

    private double panelY(double mouseY) {
        float fit = Math.min(1f, Math.min(width / (PW + 8f), height / (PH + 8f)));
        return (mouseY - height / 2.0) / fit + PH / 2.0;
    }

    private void drag(double mx) {
        double f = Math.max(0, Math.min(1, (mx - dragX) / dragW));
        if (dragging != null) dragging.set(dragging.min + f * (dragging.max - dragging.min));
        if (draggingHue) Config.hue = (float) f * 0.999f;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || closing != 0) return false;
        double mx = panelX(mouseX), my = panelY(mouseY);
        binding = BIND_NONE;
        for (Area a : areas) {
            if (a.has(mx, my)) {
                a.action().run();
                drag(mx);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        drag(panelX(mouseX));
        return dragging != null || draggingHue;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging != null || draggingHue) Config.save();
        dragging = null;
        draggingHue = false;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (panelX(mouseX) >= 240) setScroll -= (int) Math.signum(vertical);
        else scroll -= (int) Math.signum(vertical) * ROW;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding != BIND_NONE) {
            if (keyCode != GLFW.GLFW_KEY_ESCAPE) {
                int key = keyCode == GLFW.GLFW_KEY_DELETE || keyCode < 0 ? -1 : keyCode;
                if (binding == BIND_MODULE && selected != null) selected.key = key;
                if (binding == BIND_TOGGLE_ALL) Config.toggleAllKey = key;
                if (binding == BIND_PANIC) Config.panicKey = key;
                Config.save();
            }
            binding = BIND_NONE;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scroll = 0;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || ZlxzzyClient.menuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (binding == BIND_NONE && chr >= ' ' && search.length() < 24) {
            search += chr;
            scroll = 0;
            return true;
        }
        return false;
    }

    @Override
    public void close() {
        if (closing == 0) closing = System.currentTimeMillis();
    }

    @Override
    public void removed() {
        Config.save();
    }
}
