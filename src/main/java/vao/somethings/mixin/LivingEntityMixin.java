package vao.somethings.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilityRegistry;
import vao.somethings.config.ConfigManager;
import vao.somethings.config.ModConfig;
import vao.somethings.core.MobEnhancementManager;
import vao.somethings.data.MobEnhancementData;
import vao.somethings.data.ModAttachments;
import vao.somethings.rank.MobRank;
import vao.somethings.register.ModLootTables;

@Mixin(value = LivingEntity.class, priority = 2000)
public abstract class LivingEntityMixin extends Entity {
    protected LivingEntityMixin(EntityType<?> type, World world) {
        super(type, world);
    }

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void somethingsmonstery$handleProjectileNegation(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof MobEntity mob && !mob.getWorld().isClient()) {
            MobEnhancementData data = ModAttachments.get(mob);
            if (data.getRank().isEnhanced()
                    && source.isIn(DamageTypeTags.IS_PROJECTILE)
                    && source.getSource() instanceof PersistentProjectileEntity) {
                for (Ability ability : AbilityRegistry.resolve(data.getAbilityIds())) {
                    if (ability.negatesProjectileDamage()) {
                        ability.onDamaged(mob, source, amount, data);
                        cir.setReturnValue(false);
                        return;
                    }
                }
            }
        }
    }

    @Inject(method = "damage", at = @At("TAIL"))
    private void somethingsmonstery$onDamagedAndDamageToTarget(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (this.getWorld().isClient() || !cir.getReturnValue()) {
            return;
        }

        // Defender abilities
        if ((Object) this instanceof MobEntity mob) {
            MobEnhancementData data = ModAttachments.get(mob);
            if (data.getRank().isEnhanced()) {
                for (Ability ability : AbilityRegistry.resolve(data.getAbilityIds())) {
                    ability.onDamaged(mob, source, amount, data);
                }
                if (ConfigManager.get().turnOnGlowingMobs && !mob.hasStatusEffect(StatusEffects.GLOWING)) {
                    mob.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 2400));
                }
            }
        }

        // Attacker onDamageToTarget abilities (e.g., Lifesteal)
        Entity attacker = source.getAttacker();
        if (attacker instanceof MobEntity attackerMob && !(attacker instanceof ServerPlayerEntity)) {
            MobEnhancementData attackerData = ModAttachments.get(attackerMob);
            if (attackerData.getRank().isEnhanced()) {
                for (Ability ability : AbilityRegistry.resolve(attackerData.getAbilityIds())) {
                    ability.onDamageToTarget(attackerMob, (LivingEntity) (Object) this, source, amount, attackerData);
                }
            }
        }
    }

    @Inject(
            method = "onAttacking",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/LivingEntity;attacking:Lnet/minecraft/entity/LivingEntity;",
                    opcode = Opcodes.PUTFIELD,
                    ordinal = 0,
                    shift = At.Shift.AFTER
            )
    )
    private void somethingsmonstery$onAttack(Entity target, CallbackInfo ci) {
        if (!this.getWorld().isClient() && (Object) this instanceof MobEntity mob && target instanceof LivingEntity livingTarget) {
            MobEnhancementData data = ModAttachments.get(mob);
            if (data.getRank().isEnhanced()) {
                for (Ability ability : AbilityRegistry.resolve(data.getAbilityIds())) {
                    ability.onAttack(mob, livingTarget, data);
                }
            }
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void somethingsmonstery$tickMob(CallbackInfo ci) {
        if ((Object) this instanceof MobEntity mob) {
            MobEnhancementManager.tickMob(mob);
        }
    }

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void somethingsmonstery$onDeath(DamageSource damageSource, CallbackInfo ci) {
        if (!this.getWorld().isClient() && (Object) this instanceof MobEntity mob) {
            MobEnhancementData data = ModAttachments.get(mob);
            ServerBossBar bossBar = data.getBossBarNullable();
            if (bossBar != null) {
                bossBar.clearPlayers();
            }
            if (data.getRank().isEnhanced()) {
                for (Ability ability : AbilityRegistry.resolve(data.getAbilityIds())) {
                    ability.onDeath(mob, damageSource, data);
                }
            }
        }
    }

    @Inject(method = "dropLoot", at = @At("TAIL"))
    private void somethingsmonstery$dropBonusLoot(DamageSource source, boolean causedByPlayer, CallbackInfo ci) {
        if (this.getWorld().isClient() || !((Object) this instanceof MobEntity mob)) {
            return;
        }
        ModConfig cfg = ConfigManager.get();
        if (cfg.disableLootDrops || (cfg.onlyDropLootIfKilledByPlayers && !causedByPlayer)) {
            return;
        }
        MobRank rank = ModAttachments.getRank(mob);
        if (!rank.isEnhanced()) {
            return;
        }

        MinecraftServer server = this.getWorld().getServer();
        if (server == null || !(this.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }

        LootContextParameterSet params = new LootContextParameterSet.Builder(serverWorld)
                .add(LootContextParameters.THIS_ENTITY, this)
                .add(LootContextParameters.ORIGIN, this.getPos())
                .add(LootContextParameters.DAMAGE_SOURCE, source)
                .addOptional(LootContextParameters.ATTACKING_ENTITY, source.getAttacker())
                .addOptional(LootContextParameters.DIRECT_ATTACKING_ENTITY, source.getSource())
                .build(LootContextTypes.ENTITY);

        LootTable eliteTable = server.getReloadableRegistries().getLootTable(ModLootTables.ELITE_LOOT);
        LootTable ultraTable = server.getReloadableRegistries().getLootTable(ModLootTables.ULTRA_LOOT);
        LootTable eldritchTable = server.getReloadableRegistries().getLootTable(ModLootTables.ELDRITCH_LOOT);

        switch (rank) {
            case ELITE -> eliteTable.generateLoot(params, this::dropStack);
            case ULTRA -> {
                ultraTable.generateLoot(params, this::dropStack);
                if (cfg.combinedLootDrop) {
                    eliteTable.generateLoot(params, this::dropStack);
                }
            }
            case ELDRITCH -> {
                eldritchTable.generateLoot(params, this::dropStack);
                if (cfg.combinedLootDrop) {
                    eliteTable.generateLoot(params, this::dropStack);
                    ultraTable.generateLoot(params, this::dropStack);
                }
            }
            default -> {
            }
        }
    }
}
