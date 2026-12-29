package pl.zlxzzy.visuals.mixin;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.zlxzzy.visuals.Modules;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void zlxzzy$lowerStart(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
        matrices.push();
        if (Modules.fire.enabled) matrices.translate(0.0, -Modules.fire.get("lower"), 0.0);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void zlxzzy$lowerEnd(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
        matrices.pop();
    }
}
