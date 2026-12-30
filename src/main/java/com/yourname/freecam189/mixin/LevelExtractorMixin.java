package com.yourname.freecam189.mixin;

import com.yourname.freecam189.Freecam189;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {

    @Shadow protected abstract EntityRenderState extractEntity(Entity entity, float partialTick);

    // Minecraft skips drawing your own character from another viewpoint, so add it here
    @Inject(method = "extractVisibleEntities", at = @At("RETURN"))
    private void freecam189$addPlayer(Camera camera, Frustum frustum, DeltaTracker deltaTracker,
            LevelRenderState renderState, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!Freecam189.isActive() || mc.level == null || mc.player == null) return;

        float partial = deltaTracker.getGameTimeDeltaPartialTick(
                !mc.level.tickRateManager().isEntityFrozen(mc.player));
        renderState.entityRenderStates.add(extractEntity(mc.player, partial));
    }
}
