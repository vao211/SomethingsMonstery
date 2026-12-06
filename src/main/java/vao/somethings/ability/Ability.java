package vao.somethings.ability;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import vao.somethings.data.MobEnhancementData;

public interface Ability {
    String getId();

    String getDisplayName();

    boolean isEnabled();

    AbilityType getAbilityType();

    AbilitySubType getAbilitySubType();

    default boolean negatesProjectileDamage() {
        return false;
    }

    default void onAbilityUse(MobEntity mob, MobEnhancementData data) {
    }

    default void passiveApply(MobEntity mob, MobEnhancementData data) {
    }

    default void onDamaged(MobEntity mob, DamageSource source, float amount, MobEnhancementData data) {
    }

    default void onAttack(MobEntity attacker, LivingEntity target, MobEnhancementData data) {
    }

    default void onDamageToTarget(MobEntity attacker, LivingEntity target, DamageSource source, float amount, MobEnhancementData data) {
    }

    default void onDeath(MobEntity mob, DamageSource damageSource, MobEnhancementData data) {
    }
}
