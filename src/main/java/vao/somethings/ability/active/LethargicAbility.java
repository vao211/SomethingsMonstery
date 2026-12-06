package vao.somethings.ability.active;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.config.ModConfig;
import vao.somethings.data.MobEnhancementData;

public class LethargicAbility implements Ability {
    @Override
    public String getId() {
        return "lethargic";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().lethargic.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().lethargic.disabled;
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
        long time = mob.getWorld().getTime();
        long nextUse = data.getNextUseTime(getId(), time + 100L);
        if (time <= nextUse) {
            return;
        }

        ModConfig.LethargicConfig cfg = ConfigManager.get().lethargic;
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, cfg.duration, cfg.amplifier));
        data.setNextUseTime(getId(), time + cfg.cooldown);
    }
}
