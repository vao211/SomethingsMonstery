package vao.somethings.ability.active;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.config.ModConfig;
import vao.somethings.data.MobEnhancementData;

public class BurningAbility implements Ability {
    @Override
    public String getId() {
        return "burning";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().burning.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().burning.disabled;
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
        if (mob.getWorld().isClient() || target == null || !target.isAlive()) {
            return;
        }
        long time = mob.getWorld().getTime();
        long nextUse = data.getNextUseTime(getId(), time + 100L);
        if (time <= nextUse) {
            return;
        }

        ModConfig.BurningConfig cfg = ConfigManager.get().burning;
        target.setOnFireFor(cfg.fireDuration);
        data.setNextUseTime(getId(), time + cfg.cooldown);
    }
}
