package vao.somethings.ability.active;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.config.ModConfig;
import vao.somethings.data.MobEnhancementData;

public class DrowningAbility implements Ability {
    @Override
    public String getId() {
        return "drowning";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().drowning.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().drowning.disabled;
    }

    @Override
    public AbilityType getAbilityType() {
        return AbilityType.ACTIVE;
    }

    @Override
    public AbilitySubType getAbilitySubType() {
        return AbilitySubType.OFFENSIVE;
    }

    @Override
    public void onAbilityUse(MobEntity mob, MobEnhancementData data) {
        LivingEntity target = mob.getTarget();
        if (mob.getWorld().isClient() || target == null || !target.isAlive() || !mob.canSee(target)) {
            return;
        }
        if (!target.hasStatusEffect(StatusEffects.WATER_BREATHING)) {
            ModConfig.DrowningConfig cfg = ConfigManager.get().drowning;
            target.damage(mob.getDamageSources().drown(), cfg.drowningDamage);
        }
    }

    @Override
    public void onDamaged(MobEntity mob, DamageSource source, float amount, MobEnhancementData data) {
        if (source.getAttacker() instanceof LivingEntity attacker) {
            ModConfig.DrowningConfig cfg = ConfigManager.get().drowning;
            attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, cfg.waterBreathingDuration));
        }
    }
}
