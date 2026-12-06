package vao.somethings.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vao.somethings.config.ConfigManager;
import vao.somethings.config.ModConfig;
import vao.somethings.core.MobEnhancementManager;
import vao.somethings.data.MobEnhancementData;
import vao.somethings.data.ModAttachments;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin extends PlayerEntity {
    @Shadow
    public abstract ServerWorld getServerWorld();

    protected ServerPlayerEntityMixin(World world, BlockPos pos, float yaw, GameProfile gameProfile) {
        super(world, pos, yaw, gameProfile);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void somethingsmonstery$checkCrosshairBossBar(CallbackInfo ci) {
        ModConfig cfg = ConfigManager.get();
        if (!cfg.crosshairBossBars || cfg.turnOffBossBars) {
            return;
        }
        Vec3d cameraVec = getCameraPosVec(1.0F);
        Vec3d rotationVec = getRotationVec(1.0F);
        Vec3d reachVec = cameraVec.add(rotationVec.multiply(64.0D));
        EntityHitResult hit = ProjectileUtil.getEntityCollision(
                getServerWorld(),
                (ServerPlayerEntity) (Object) this,
                cameraVec,
                reachVec,
                new Box(cameraVec, reachVec).expand(1.0D),
                entity -> !entity.isSpectator()
                        && entity instanceof MobEntity mob
                        && ModAttachments.getRank(mob).isEnhanced(),
                0.0F
        );
        if (hit != null && hit.getType() == HitResult.Type.ENTITY && hit.getEntity() instanceof MobEntity mob) {
            MobEnhancementData data = ModAttachments.get(mob);
            ServerBossBar bossBar = data.getOrCreateBossBar(
                    mob.hasCustomName() ? mob.getCustomName() : MobEnhancementManager.buildTitle(mob, data)
            );
            bossBar.addPlayer((ServerPlayerEntity) (Object) this);
        }
    }
}
