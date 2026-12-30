package com.yourname.freecam189.mixin;

import com.yourname.freecam189.Freecam189;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {

    // In free camera, the mouse turns the camera and not your character
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void freecam189$turn(double yaw, double pitch, CallbackInfo ci) {
        if (Freecam189.isFree() && (Object) this == Minecraft.getInstance().player) {
            Freecam189.turnCamera(yaw, pitch);
            ci.cancel();
        }
    }
}
