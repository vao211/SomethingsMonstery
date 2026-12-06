package vao.somethings.ability.passive;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.data.MobEnhancementData;

public class SpeedsterAbility implements Ability {
    @Override
    public String getId() {
        return "speedster";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().speedster.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().speedster.disabled;
    }

    @Override
    public AbilityType getAbilityType() {
        return AbilityType.PASSIVE;
    }

    @Override
    public AbilitySubType getAbilitySubType() {
        return AbilitySubType.OFFENSIVE;
    }

    @Override
    public void passiveApply(MobEntity mob, MobEnhancementData data) {
        if (!mob.hasStatusEffect(StatusEffects.SPEED)) {
            mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 10000, ConfigManager.get().speedster.amplifier));
        }
    }
}
