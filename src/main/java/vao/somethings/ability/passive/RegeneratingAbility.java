package vao.somethings.ability.passive;

import net.minecraft.entity.mob.MobEntity;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.data.MobEnhancementData;

public class RegeneratingAbility implements Ability {
    @Override
    public String getId() {
        return "regenerating";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().regenerating.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().regenerating.disabled;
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
        mob.heal(ConfigManager.get().regenerating.healAmount);
    }
}
