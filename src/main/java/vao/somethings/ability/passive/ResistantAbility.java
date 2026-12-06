package vao.somethings.ability.passive;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.data.MobEnhancementData;

public class ResistantAbility implements Ability {
    @Override
    public String getId() {
        return "resistant";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().resistant.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().resistant.disabled;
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
    public void passiveApply(MobEntity mob, MobEnhancementData data) {
        if (!mob.hasStatusEffect(StatusEffects.RESISTANCE)) {
            mob.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 10000, ConfigManager.get().resistant.amplifier));
        }
    }
}
