package vao.somethings.ability.active;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.config.ModConfig;
import vao.somethings.data.MobEnhancementData;

public class SprinterAbility implements Ability {
    @Override
    public String getId() {
        return "sprinter";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().sprinter.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().sprinter.disabled;
    }

    @Override
    public AbilityType getAbilityType() {
        return AbilityType.ACTIVE;
    }

    @Override
    public AbilitySubType getAbilitySubType() {
        return AbilitySubType.DEFENSIVE;
    }

    @Override
    public void onAbilityUse(MobEntity mob, MobEnhancementData data) {
        if (mob.getWorld().isClient()) {
            return;
        }
        long time = mob.getWorld().getTime();
        long nextUse = data.getNextUseTime(getId(), 0L);
        if (time <= nextUse) {
            return;
        }

        ModConfig.SprinterConfig cfg = ConfigManager.get().sprinter;
        mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, cfg.duration, cfg.amplifier));
        data.setNextUseTime(getId(), time + cfg.cooldown);
    }
}
