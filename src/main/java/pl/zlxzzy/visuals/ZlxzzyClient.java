package pl.zlxzzy.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public class ZlxzzyClient implements ClientModInitializer {
    static KeyBinding menuKey;
    private static final Set<Integer> held = new HashSet<>();
    private static final Set<String> beforeToggleAll = new HashSet<>();

    @Override
    public void onInitializeClient() {
        Config.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.zlxzzy.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.zlxzzy"));

        ClientTickEvents.END_CLIENT_TICK.register(ZlxzzyClient::tick);
        HudRenderCallback.EVENT.register((context, tickCounter) -> Hud.render(context));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (world.isClient && player == client.player && !player.isSpectator()) Effects.onAttack(client, entity);
            return ActionResult.PASS;
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.save());
    }

    private static void tick(MinecraftClient client) {
        while (menuKey.wasPressed()) {
            if (client.currentScreen == null) client.setScreen(new MenuScreen());
        }
        pollBinds(client);
        Effects.tick(client);
    }

    /** Bindy działają tylko w grze, bez otwartego ekranu (czat, ekwipunek itd.). */
    private static void pollBinds(MinecraftClient client) {
        long window = client.getWindow().getHandle();
        Set<Integer> bound = new HashSet<>();
        for (Module m : Modules.ALL) if (m.key >= 0) bound.add(m.key);
        if (Config.toggleAllKey >= 0) bound.add(Config.toggleAllKey);
        if (Config.panicKey >= 0) bound.add(Config.panicKey);

        for (int key : bound) {
            boolean down = InputUtil.isKeyPressed(window, key);
            boolean pressed = down && !held.contains(key);
            if (down) held.add(key); else held.remove(key);
            if (!pressed || client.currentScreen != null) continue;

            for (Module m : Modules.ALL) if (m.key == key) m.toggle();
            if (key == Config.toggleAllKey) toggleAll();
            if (key == Config.panicKey) panic();
            Config.save();
        }
    }

    /** Wyłącza wszystko; drugie naciśnięcie przywraca poprzedni zestaw. */
    private static void toggleAll() {
        boolean any = Modules.ALL.stream().anyMatch(m -> m.enabled);
        if (any) {
            beforeToggleAll.clear();
            for (Module m : Modules.ALL) {
                if (m.enabled) beforeToggleAll.add(m.id);
                m.enabled = false;
            }
        } else {
            for (Module m : Modules.ALL) if (beforeToggleAll.contains(m.id)) m.enabled = true;
        }
    }

    public static void panic() {
        for (Module m : Modules.ALL) m.enabled = false;
        beforeToggleAll.clear();
    }
}
