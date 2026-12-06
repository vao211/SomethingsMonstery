package vao.somethings.client.mixin;

import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import vao.somethings.client.extensions.EntityRenderDispatcherExtensions;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin implements EntityRenderDispatcherExtensions {
    @Unique
    private Entity somethingsmonstery$targetedEnhanced;

    @Override
    public void somethingsmonstery$setTargetedEnhanced(Entity target) {
        this.somethingsmonstery$targetedEnhanced = target;
    }

    @Override
    public Entity somethingsmonstery$getTargetedEnhanced() {
        return this.somethingsmonstery$targetedEnhanced;
    }
}
