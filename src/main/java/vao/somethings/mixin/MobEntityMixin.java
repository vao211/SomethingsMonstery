package vao.somethings.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vao.somethings.config.ConfigManager;
import vao.somethings.config.ModConfig;
import vao.somethings.core.MobEnhancementManager;
import vao.somethings.data.MobEnhancementData;
import vao.somethings.data.ModAttachments;
import vao.somethings.rank.MobRank;

@Mixin(value = MobEntity.class, priority = 2000)
public abstract class MobEntityMixin extends LivingEntity {
    protected MobEntityMixin(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        MobEntity self = (MobEntity) (Object) this;
        MobEnhancementData data = ModAttachments.get(self);
        ModConfig cfg = ConfigManager.get();
        if (data.getRank().isEnhanced() && !cfg.turnOffBossBars && !cfg.crosshairBossBars) {
            ServerBossBar bossBar = data.getOrCreateBossBar(
                    self.hasCustomName() ? self.getCustomName() : MobEnhancementManager.buildTitle(self, data)
            );
            bossBar.addPlayer(player);
        }
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        MobEntity self = (MobEntity) (Object) this;
        MobEnhancementData data = ModAttachments.get(self);
        ServerBossBar bossBar = data.getBossBarNullable();
        if (bossBar != null) {
            bossBar.removePlayer(player);
        }
    }

    @Inject(method = "getXpToDrop", at = @At("RETURN"), cancellable = true)
    private void somethingsmonstery$multiplyXpDrop(CallbackInfoReturnable<Integer> cir) {
        MobEntity self = (MobEntity) (Object) this;
        MobRank rank = ModAttachments.getRank(self);
        if (!rank.isEnhanced()) {
            return;
        }
        int baseXp = cir.getReturnValue();
        ModConfig cfg = ConfigManager.get();
        int multiplier = switch (rank) {
            case ELITE -> cfg.eliteXpMultiplier;
            case ULTRA -> cfg.ultraXpMultiplier;
            case ELDRITCH -> cfg.eldritchXpMultiplier;
            default -> 1;
        };
        cir.setReturnValue(baseXp * Math.max(1, multiplier));
    }
}
