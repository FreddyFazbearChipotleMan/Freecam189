package com.yourname.freecam189.mixin;

import com.yourname.freecam189.Freecam189;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void freecam189$hideHand(CallbackInfo ci) {
        if (Freecam189.isActive()) ci.cancel();
    }
}
