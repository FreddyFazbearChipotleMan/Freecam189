package com.yourname.freecam189.mixin;

import com.yourname.freecam189.Freecam189;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraMixin {

    @Shadow private float eyeHeight;
    @Shadow private float eyeHeightOld;

    // Switch viewpoint instantly instead of sliding between eye heights
    @Inject(method = "setEntity", at = @At("HEAD"))
    private void freecam189$snapEyeHeight(Entity entity, CallbackInfo ci) {
        if (entity != null) {
            eyeHeight = eyeHeightOld = entity.getEyeHeight();
        }
    }

    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void freecam189$fov(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (Freecam189.isActive() && Freecam189.SETTINGS.fov > 0) {
            cir.setReturnValue((float) Freecam189.SETTINGS.fov);
        }
    }
}
