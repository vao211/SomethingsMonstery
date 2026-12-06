package vao.somethings.ability.passive;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.sound.SoundEvents;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.config.ModConfig;
import vao.somethings.data.MobEnhancementData;

public class UndyingAbility implements Ability {
    @Override
    public String getId() {
        return "undying";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().undying.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().undying.disabled;
    }

    @Override
    public AbilityType getAbilityType() {
        return AbilityType.PASSIVE;
    }

    @Override
    public AbilitySubType getAbilitySubType() {
        return AbilitySubType.DEFENSIVE;
    }

    @Override
    public void onDamaged(MobEntity mob, DamageSource source, float amount, MobEnhancementData data) {
        if (!data.isUndyingUsed() && mob.isAlive() && mob.getHealth() <= mob.getMaxHealth() / 2.0F) {
            ModConfig.UndyingConfig cfg = ConfigManager.get().undying;
            mob.playSound(SoundEvents.ITEM_TOTEM_USE, 1.0F, 1.0F);
            mob.setHealth(mob.getMaxHealth());
            mob.clearStatusEffects();
            mob.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, cfg.regenerationDuration, cfg.regenerationAmplifier));
            mob.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, cfg.absorptionDuration, cfg.absorptionAmplifier));
            mob.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, cfg.fireResistanceDuration, 0));
            mob.getWorld().sendEntityStatus(mob, (byte) 35);
            data.setUndyingUsed(true);
        }
    }
}
