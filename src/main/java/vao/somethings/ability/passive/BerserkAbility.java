package vao.somethings.ability.passive;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.data.MobEnhancementData;

public class BerserkAbility implements Ability {
    @Override
    public String getId() {
        return "berserk";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().berserk.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().berserk.disabled;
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
        if (!mob.hasStatusEffect(StatusEffects.STRENGTH)) {
            mob.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 10000, ConfigManager.get().berserk.amplifier));
        }
    }

    @Override
    public void onDamaged(MobEntity mob, DamageSource source, float amount, MobEnhancementData data) {
        mob.setHealth(Math.max(0.0F, mob.getHealth() - amount));
    }
}
