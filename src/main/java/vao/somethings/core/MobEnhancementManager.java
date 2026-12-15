package vao.somethings.core;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import vao.somethings.SomethingsMonstery;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilityRegistry;
import vao.somethings.config.ConfigManager;
import vao.somethings.config.ModConfig;
import vao.somethings.data.MobEnhancementData;
import vao.somethings.data.ModAttachments;
import vao.somethings.persistent_state.SoothingLanternPersistentState;
import vao.somethings.rank.MobRank;
import vao.somethings.register.ModTagKeys;

import java.util.List;

public final class MobEnhancementManager {
    public static final Identifier LATE_ENHANCEMENT_PHASE = SomethingsMonstery.id("late_enhancement");

    private static final Identifier ELITE_HEALTH_ID = SomethingsMonstery.id("elite_health_boost");
    private static final Identifier ULTRA_HEALTH_ID = SomethingsMonstery.id("ultra_health_boost");
    private static final Identifier ELDRITCH_HEALTH_ID = SomethingsMonstery.id("eldritch_health_boost");

    private MobEnhancementManager() {
    }

    public static void init() {
        // Ensure our entity load listener runs AFTER other mods in DEFAULT_PHASE
        ServerEntityEvents.ENTITY_LOAD.addPhaseOrdering(Event.DEFAULT_PHASE, LATE_ENHANCEMENT_PHASE);
        ServerEntityEvents.ENTITY_LOAD.register(LATE_ENHANCEMENT_PHASE, (entity, world) -> {
            if (entity instanceof MobEntity mob) {
                // Ensure attachment exists; actual evaluation happens after 1 tick
                // so all other stat-modifying mods finish initializing the mob first.
                ModAttachments.get(mob);
            }
        });
    }

    public static boolean isEligibleForEnhancement(MobEntity mob, ServerWorld world) {
        ModConfig cfg = ConfigManager.get();

        // Check world.getTime() activation delay (default 2 hours = 144,000 ticks)
        if (world.getTime() < cfg.getActivationDelayTicks()) {
            return false;
        }

        // Ignore named mobs if configured
        if (cfg.ignoreNamedMobs && mob.hasCustomName()) {
            return false;
        }

        EntityType<?> type = mob.getType();

        // Priority 1: Whitelist (excluded mobs) always takes highest priority
        if (cfg.isWhitelisted(type) || type.isIn(ModTagKeys.BLACKLIST)) {
            return false;
        }

        // Soothing Lantern blocks enhancement in its chunk
        if (SoothingLanternPersistentState.get(world).containsChunk(mob.getChunkPos())) {
            return false;
        }

        // Priority 2: Addition List (always allowed if not whitelisted)
        if (cfg.isInAdditionList(type) || type.isIn(ModTagKeys.ALLOWED)) {
            return true;
        }

        // Priority 3: Default lists (Hostile & Neutral toggles)
        return (cfg.enhanceHostileMobs && mob instanceof Monster)
                || (cfg.enhanceNeutralMobs && mob instanceof Angerable);
    }

    public static void evaluateMob(MobEntity mob, ServerWorld world, MobEnhancementData data) {
        if (data.getRank() != MobRank.UNDECIDED) {
            return;
        }

        if (!isEligibleForEnhancement(mob, world)) {
            data.setRank(MobRank.NONE);
            ModAttachments.sync(mob, data);
            return;
        }

        ModConfig cfg = ConfigManager.get();
        EntityType<?> type = mob.getType();
        double roll = AbilityRegistry.RANDOM.nextDouble();

        MobRank rolledRank = MobRank.NONE;
        if (type.isIn(ModTagKeys.ALWAYS_ELDRITCH) || roll <= cfg.eldritchSpawnRate) {
            rolledRank = MobRank.ELDRITCH;
        } else if (type.isIn(ModTagKeys.ALWAYS_ULTRA) || roll <= cfg.ultraSpawnRate) {
            rolledRank = MobRank.ULTRA;
        } else if (type.isIn(ModTagKeys.ALWAYS_ELITE) || roll <= cfg.eliteSpawnRate) {
            rolledRank = MobRank.ELITE;
        }

        if (rolledRank.isEnhanced()) {
            applyRankAndAbilities(mob, data, rolledRank);
        } else {
            data.setRank(MobRank.NONE);
            ModAttachments.sync(mob, data);
        }
    }

    public static void forceRank(MobEntity mob, MobRank rank) {
        MobEnhancementData data = ModAttachments.get(mob);
        removeHealthModifiers(mob);
        data.setHealthIncreased(false);
        data.setTitleSet(false);
        data.setUndyingUsed(false);
        data.clearAbilities();
        mob.setCustomName(null);

        if (rank.isEnhanced()) {
            applyRankAndAbilities(mob, data, rank);
        } else {
            data.setRank(MobRank.NONE);
            ServerBossBar bar = data.getBossBarNullable();
            if (bar != null) {
                bar.clearPlayers();
            }
            ModAttachments.sync(mob, data);
        }
    }

    private static void applyRankAndAbilities(MobEntity mob, MobEnhancementData data, MobRank rank) {
        ModConfig cfg = ConfigManager.get();
        data.setRank(rank);

        int minMods;
        int maxMods;
        switch (rank) {
            case ELITE -> {
                minMods = cfg.eliteMinModifiers;
                maxMods = cfg.eliteMaxModifiers;
            }
            case ULTRA -> {
                minMods = cfg.ultraMinModifiers;
                maxMods = cfg.ultraMaxModifiers;
            }
            case ELDRITCH -> {
                minMods = cfg.eldritchMinModifiers;
                maxMods = cfg.eldritchMaxModifiers;
            }
            default -> {
                minMods = 0;
                maxMods = 0;
            }
        }
        if (maxMods < minMods) {
            maxMods = minMods;
        }
        int numAbilities = minMods == maxMods
                ? minMods
                : AbilityRegistry.RANDOM.nextInt(minMods, maxMods + 1);

        List<String> chosen = AbilityRegistry.pickRandomAbilityIds(numAbilities, mob.getType());
        data.setAbilityIds(chosen);

        applyHealthMultiplier(mob, data);
        applyTitleIfNeeded(mob, data);
        applyGlowingIfEnabled(mob);
        ModAttachments.sync(mob, data);
    }

    /**
     * Applies max health multiplier using ADD_MULTIPLIED_TOTAL so it multiplies
     * on top of any base or additive health buffs applied by other mods.
     */
    public static void applyHealthMultiplier(MobEntity mob, MobEnhancementData data) {
        if (data.isHealthIncreased() || !data.getRank().isEnhanced()) {
            return;
        }
        ModConfig cfg = ConfigManager.get();
        Identifier modifierId;
        double multiplier;
        switch (data.getRank()) {
            case ELITE -> {
                modifierId = ELITE_HEALTH_ID;
                multiplier = cfg.eliteHealthMultiplier;
            }
            case ULTRA -> {
                modifierId = ULTRA_HEALTH_ID;
                multiplier = cfg.ultraHealthMultiplier;
            }
            case ELDRITCH -> {
                modifierId = ELDRITCH_HEALTH_ID;
                multiplier = cfg.eldritchHealthMultiplier;
            }
            default -> {
                return;
            }
        }

        double bonusRatio = Math.max(0.0, multiplier - 1.0);
        EntityAttributeInstance maxHealthAttr = mob.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (maxHealthAttr != null && bonusRatio > 0.0) {
            if (!maxHealthAttr.hasModifier(modifierId)) {
                maxHealthAttr.addPersistentModifier(new EntityAttributeModifier(
                        modifierId,
                        bonusRatio,
                        EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                ));
            }
            mob.setHealth(mob.getMaxHealth());
        }
        data.setHealthIncreased(true);
    }

    private static void removeHealthModifiers(MobEntity mob) {
        EntityAttributeInstance maxHealthAttr = mob.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.removeModifier(ELITE_HEALTH_ID);
            maxHealthAttr.removeModifier(ULTRA_HEALTH_ID);
            maxHealthAttr.removeModifier(ELDRITCH_HEALTH_ID);
        }
    }

    public static Text buildTitle(MobEntity mob, MobEnhancementData data) {
        ModConfig cfg = ConfigManager.get();
        String baseName = mob.getType().getName().getString();
        if (cfg.genericTitles) {
            String tier = data.getRank().name().toLowerCase();
            String capitalized = Character.toUpperCase(tier.charAt(0)) + tier.substring(1);
            return Text.literal(capitalized + " " + baseName);
        }
        StringBuilder sb = new StringBuilder();
        for (Ability ability : AbilityRegistry.resolve(data.getAbilityIds())) {
            sb.append(ability.getDisplayName()).append(" ");
        }
        sb.append(baseName);
        return Text.literal(sb.toString());
    }

    private static void applyTitleIfNeeded(MobEntity mob, MobEnhancementData data) {
        ModConfig cfg = ConfigManager.get();
        if (!data.isTitleSet() && !mob.hasCustomName() && !cfg.turnOffTitles && data.getRank().isEnhanced()) {
            mob.setCustomName(buildTitle(mob, data));
            data.setTitleSet(true);
        }
    }

    private static void applyGlowingIfEnabled(MobEntity mob) {
        if (!ConfigManager.get().turnOnGlowingMobs) {
            return;
        }
        StatusEffectInstance current = mob.getStatusEffect(StatusEffects.GLOWING);
        if (current == null || current.getDuration() < 40) {
            mob.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 200, 0, false, false));
        }
    }

    public static void tickMob(MobEntity mob) {
        if (mob.getWorld().isClient() || !(mob.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }
        MobEnhancementData data = ModAttachments.get(mob);

        if (data.getRank() == MobRank.UNDECIDED) {
            // Wait 1 tick after load so other mods' spawn/load/first-tick stat modifiers finish first
            if (data.getEvaluationDelayTicks() < 1) {
                data.incrementEvaluationDelayTicks();
                return;
            }
            evaluateMob(mob, serverWorld, data);
        }

        if (!data.getRank().isEnhanced()) {
            return;
        }

        // Ensure health, title, and glowing are applied
        applyHealthMultiplier(mob, data);
        applyTitleIfNeeded(mob, data);
        applyGlowingIfEnabled(mob);

        // Update boss bar
        ModConfig cfg = ConfigManager.get();
        if (!cfg.turnOffBossBars) {
            Text barTitle = mob.hasCustomName() ? mob.getCustomName() : buildTitle(mob, data);
            ServerBossBar bossBar = data.getOrCreateBossBar(barTitle);
            bossBar.setName(barTitle);
            bossBar.setColor(data.getRank().getBossBarColor());
            bossBar.setPercent(Math.max(0.0F, Math.min(1.0F, mob.getHealth() / Math.max(1.0F, mob.getMaxHealth()))));

            if (cfg.crosshairBossBars) {
                List<ServerPlayerEntity> currentPlayers = List.copyOf(bossBar.getPlayers());
                for (ServerPlayerEntity player : currentPlayers) {
                    if (!isPlayerLookingAt(player, mob)) {
                        bossBar.removePlayer(player);
                    }
                }
            }
        } else {
            ServerBossBar bossBar = data.getBossBarNullable();
            if (bossBar != null && !bossBar.getPlayers().isEmpty()) {
                bossBar.clearPlayers();
            }
        }

        // Tick passive and active abilities
        for (Ability ability : AbilityRegistry.resolve(data.getAbilityIds())) {
            ability.passiveApply(mob, data);
            ability.onAbilityUse(mob, data);
        }
    }

    public static boolean isPlayerLookingAt(ServerPlayerEntity player, MobEntity targetMob) {
        Vec3d eyePos = player.getEyePos();
        Vec3d lookVec = player.getRotationVec(1.0F);
        Vec3d endPos = eyePos.add(lookVec.multiply(64.0D));
        EntityHitResult hit = ProjectileUtil.getEntityCollision(
                player.getWorld(),
                player,
                eyePos,
                endPos,
                new Box(eyePos, endPos).expand(1.0D),
                entity -> !entity.isSpectator() && entity instanceof MobEntity,
                0.0F
        );
        return hit != null && hit.getType() == HitResult.Type.ENTITY && hit.getEntity().equals(targetMob);
    }
}
