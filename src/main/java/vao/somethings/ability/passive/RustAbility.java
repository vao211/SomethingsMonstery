package vao.somethings.ability.passive;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.data.MobEnhancementData;

public class RustAbility implements Ability {
    @Override
    public String getId() {
        return "rust";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().rust.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().rust.disabled;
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
    public void onAttack(MobEntity attacker, LivingEntity target, MobEnhancementData data) {
        if (!target.isAlive()) {
            return;
        }
        int dmg = ConfigManager.get().rust.equipmentDamage;
        damageSlot(target, EquipmentSlot.HEAD, dmg);
        damageSlot(target, EquipmentSlot.CHEST, dmg);
        damageSlot(target, EquipmentSlot.LEGS, dmg);
        damageSlot(target, EquipmentSlot.FEET, dmg);
    }

    private static void damageSlot(LivingEntity target, EquipmentSlot slot, int damage) {
        if (target.hasStackEquipped(slot)) {
            target.getEquippedStack(slot).damage(damage, target, slot);
        }
    }
}
