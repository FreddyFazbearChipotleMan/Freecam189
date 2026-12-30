package com.yourname.freecam189.mixin;

import com.yourname.freecam189.Freecam189;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Hud.class)
public class HudMixin {

    // Keep showing your own health, hotbar and so on
    @Inject(method = "getCameraPlayer", at = @At("HEAD"), cancellable = true)
    private void freecam189$hudPlayer(CallbackInfoReturnable<Player> cir) {
        if (Freecam189.isActive()) cir.setReturnValue(Minecraft.getInstance().player);
    }

    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void freecam189$hideCrosshair(CallbackInfo ci) {
        if (Freecam189.isActive()) ci.cancel();
    }
}
