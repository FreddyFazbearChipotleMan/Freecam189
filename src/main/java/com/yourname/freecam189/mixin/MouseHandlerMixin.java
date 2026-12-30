package com.yourname.freecam189.mixin;

import com.yourname.freecam189.Freecam189;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

    // No attacking or placing while flying the camera
    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void freecam189$blockClicks(long window, MouseButtonInfo button, int action, CallbackInfo ci) {
        if (action == 1 && freecam189$flying()) ci.cancel();
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void freecam189$scrollSpeed(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (yOffset != 0 && freecam189$flying()) {
            Freecam189.scrollSpeed(yOffset);
            ci.cancel();
        }
    }

    private static boolean freecam189$flying() {
        Minecraft mc = Minecraft.getInstance();
        return Freecam189.isFree() && mc.gui.screen() == null && mc.gui.overlay() == null;
    }
}
