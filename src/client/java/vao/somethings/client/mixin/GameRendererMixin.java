package vao.somethings.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vao.somethings.client.extensions.GameRendererExtensions;
import vao.somethings.config.ConfigManager;
import vao.somethings.data.ModAttachments;

@Mixin(GameRenderer.class)
public class GameRendererMixin implements GameRendererExtensions {
    @Unique
    private Entity somethingsmonstery$targetedEnhanced;

    @Shadow
    @Final
    MinecraftClient client;

    @Inject(
            method = "renderWorld",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/MinecraftClient;getProfiler()Lnet/minecraft/util/profiler/Profiler;",
                    ordinal = 0
            )
    )
    private void somethingsmonstery$updateTargeted(RenderTickCounter tickCounter, CallbackInfo ci) {
        this.somethingsmonstery$updateTargetedEnhanced(tickCounter.getTickDelta(true));
    }

    @Override
    public void somethingsmonstery$updateTargetedEnhanced(float tickDelta) {
        this.somethingsmonstery$targetedEnhanced = null;
        if (!ConfigManager.get().distantVisibleNameTags || this.client.targetedEntity != null) {
            return;
        }
        var camera = this.client.getCameraEntity();
        if (camera != null && this.client.world != null) {
            var cameraVec = camera.getCameraPosVec(tickDelta);
            var rotationVec = camera.getRotationVec(1.0F);
            var reachVec = cameraVec.add(rotationVec.multiply(64.0));
            var box = camera.getBoundingBox().stretch(rotationVec.multiply(64.0)).expand(1.0);

            var hitResult = ProjectileUtil.raycast(
                    camera,
                    cameraVec,
                    reachVec,
                    box,
                    entity -> !entity.isSpectator()
                            && entity.canHit()
                            && entity instanceof MobEntity mob
                            && ModAttachments.getRank(mob).isEnhanced(),
                    4096.0
            );
            if (hitResult != null) {
                this.somethingsmonstery$targetedEnhanced = hitResult.getEntity();
            }
        }
    }

    @Override
    public Entity somethingsmonstery$getTargetedEnhanced() {
        return this.somethingsmonstery$targetedEnhanced;
    }
}
