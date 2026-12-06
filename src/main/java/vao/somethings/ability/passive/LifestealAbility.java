package vao.somethings.ability.passive;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.data.MobEnhancementData;

public class LifestealAbility implements Ability {
    @Override
    public String getId() {
        return "lifesteal";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().lifesteal.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().lifesteal.disabled;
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
    public void onDamageToTarget(MobEntity attacker, LivingEntity target, DamageSource source, float amount, MobEnhancementData data) {
        attacker.heal((float) (amount * ConfigManager.get().lifesteal.lifestealHealProportion));
    }
}
