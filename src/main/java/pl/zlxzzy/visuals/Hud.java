package pl.zlxzzy.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class Hud {
    private static final Deque<Long> left = new ArrayDeque<>();
    private static final Deque<Long> right = new ArrayDeque<>();

    public static void click(int button) {
        if (button == 0) left.add(System.currentTimeMillis());
        if (button == 1) right.add(System.currentTimeMillis());
    }

    private static int cps(Deque<Long> clicks) {
        long limit = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peekFirst() < limit) clicks.pollFirst();
        return clicks.size();
    }

    private static int argb(double alpha, int rgb) {
        return ((int) (Math.max(0, Math.min(1, alpha)) * 255) << 24) | rgb;
    }

    static void render(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        long now = System.currentTimeMillis();

        Module s = Modules.screen;
        if (s.enabled) {
            int rgb = s.color();
            if (s.get("overlay") > 0) ctx.fill(0, 0, w, h, argb(s.get("overlay"), rgb));
            int depth = Math.min(w, h) / 6;
            for (int i = 0; i < depth; i += 2) {
                double f = 1 - (double) i / depth;
                int c = argb(s.get("vignette") * f * f, 0);
                ctx.fill(i, i, w - i, i + 2, c);
                ctx.fill(i, h - i - 2, w - i, h - i, c);
                ctx.fill(i, i + 2, i + 2, h - i - 2, c);
                ctx.fill(w - i - 2, i + 2, w - i, h - i - 2, c);
            }
            long since = now - Effects.lastHurt;
            if (since < 300) ctx.fill(0, 0, w, h, argb(s.get("flash") * (1 - since / 300.0), rgb));
        }

        if (Modules.hit.enabled && Modules.hit.on("marker") && now - Effects.lastHit < 200) {
            int color = argb(1, Modules.hit.color());
            for (int i = 4; i < 8; i++) {
                for (int sx = -1; sx <= 1; sx += 2) {
                    for (int sy = -1; sy <= 1; sy += 2) {
                        int x = w / 2 + sx * i, y = h / 2 + sy * i;
                        ctx.fill(x, y, x + 1, y + 1, color);
                    }
                }
            }
        }

        if (Modules.hud.enabled) info(ctx, client, w, h);
    }

    private static void info(DrawContext ctx, MinecraftClient client, int w, int h) {
        Module m = Modules.hud;
        List<String> lines = new ArrayList<>();
        if (m.on("fps")) lines.add("FPS: " + client.getCurrentFps());
        if (m.on("cps")) lines.add("CPS: " + cps(left) + " | " + cps(right));
        if (m.on("ping") && client.getNetworkHandler() != null) {
            PlayerListEntry e = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (e != null) lines.add("Ping: " + e.getLatency() + " ms");
        }
        if (m.on("coords")) {
            lines.add(String.format("XYZ: %.1f %.1f %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ()));
        }
        if (m.on("potions")) {
            for (StatusEffectInstance e : client.player.getStatusEffects()) {
                String time = e.isInfinite() ? "∞"
                        : String.format("%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
                lines.add(e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time);
            }
        }

        int x = (int) (w * m.get("x") / 100), y = (int) (h * m.get("y") / 100);
        for (String line : lines) {
            ctx.fill(x, y, x + client.textRenderer.getWidth(line) + 8, y + 12, 0x90100A1C);
            ctx.fill(x, y, x + 2, y + 12, argb(1, m.color()));
            ctx.drawTextWithShadow(client.textRenderer, line, x + 5, y + 2, 0xFFFFFFFF);
            y += 13;
        }

        if (m.on("armor")) {
            for (int i = 3; i >= 0; i--) {
                ItemStack stack = client.player.getInventory().armor.get(i);
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, x, y);
                if (stack.isDamageable()) {
                    String durability = String.valueOf(stack.getMaxDamage() - stack.getDamage());
                    ctx.drawTextWithShadow(client.textRenderer, durability, x + 19, y + 4, 0xFFFFFFFF);
                }
                y += 17;
            }
        }
    }

    /** Wywoływane zamiast vanillowego celownika. */
    public static void crosshair(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        Module m = Modules.crosshair;
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
        int color = argb(1, m.color());
        int style = (int) m.get("style");
        int len = (int) m.get("size"), t = (int) m.get("thick"), gap = (int) m.get("gap");
        if (m.on("dynamic") && client.player != null && client.player.getVelocity().horizontalLengthSquared() > 0.005) {
            gap += 3;
        }
        int a = cx - t / 2, b = cy - t / 2;
        if (style != 1) {
            ctx.fill(a, b - gap - len, a + t, b - gap, color);
            ctx.fill(a, b + t + gap, a + t, b + t + gap + len, color);
            ctx.fill(a - gap - len, b, a - gap, b + t, color);
            ctx.fill(a + t + gap, b, a + t + gap + len, b + t, color);
        }
        if (style != 0) ctx.fill(a, b, a + t, b + t, color);
    }

    private Hud() {}
}
