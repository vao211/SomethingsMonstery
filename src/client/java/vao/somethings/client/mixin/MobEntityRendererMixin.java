package vao.somethings.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vao.somethings.client.extensions.EntityRenderDispatcherExtensions;
import vao.somethings.config.ConfigManager;

@Mixin(MobEntityRenderer.class)
public class MobEntityRendererMixin {
    @WrapOperation(
            method = "hasLabel(Lnet/minecraft/entity/mob/MobEntity;)Z",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/render/entity/EntityRenderDispatcher;targetedEntity:Lnet/minecraft/entity/Entity;"
            )
    )
    private Entity somethingsmonstery$replaceTargetedEntity(EntityRenderDispatcher instance, Operation<Entity> original) {
        if (ConfigManager.get().distantVisibleNameTags) {
            Entity enhanced = ((EntityRenderDispatcherExtensions) instance).somethingsmonstery$getTargetedEnhanced();
            if (enhanced != null) {
                return enhanced;
            }
        }
        return original.call(instance);
    }
}
