package pl.zlxzzy.visuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.zlxzzy.visuals.Modules;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Unique private double zlxzzy$extra;
    @Unique private long zlxzzy$last;

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void zlxzzy$fov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        // changingFov == false to rysowanie ręki - jej nie ruszamy
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (!changingFov || player == null) return;
        double target = 0;
        if (Modules.fov.enabled) {
            if (player.isSprinting()) target += Modules.fov.get("sprint");
            if (!player.isOnGround() && !player.getAbilities().flying && !player.isTouchingWater()) {
                target += Modules.fov.get("jump");
            }
        }
        long now = System.nanoTime();
        double ticks = Math.min(5, (now - zlxzzy$last) / 50_000_000.0);
        zlxzzy$last = now;
        double smooth = Modules.fov.get("smooth");
        zlxzzy$extra += (target - zlxzzy$extra) * (1 - Math.pow(1 - Math.min(0.99, smooth), ticks));
        cir.setReturnValue((float) (cir.getReturnValue() + zlxzzy$extra));
    }
}
