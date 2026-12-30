package com.yourname.freecam189.mixin;

import com.yourname.freecam189.Freecam189;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    // Mining, attacking and using are aimed from your character, never from the camera
    @ModifyExpressionValue(method = "pick(F)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;"))
    private Entity freecam189$pickFromPlayer(Entity original) {
        return Freecam189.isActive() ? ((Minecraft) (Object) this).player : original;
    }
}
