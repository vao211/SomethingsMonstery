package vao.somethings.ability.passive;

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

public class WitheringAbility implements Ability {
    @Override
    public String getId() {
        return "withering";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().withering.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().withering.disabled;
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
        if (source.getAttacker() instanceof LivingEntity attacker && attacker.isAlive()) {
            ModConfig.WitheringConfig cfg = ConfigManager.get().withering;
            attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, cfg.duration, cfg.amplifier));
        }
    }
}
