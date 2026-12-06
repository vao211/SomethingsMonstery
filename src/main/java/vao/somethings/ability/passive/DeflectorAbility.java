package vao.somethings.ability.passive;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.data.MobEnhancementData;

public class DeflectorAbility implements Ability {
    @Override
    public String getId() {
        return "deflector";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().deflector.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().deflector.disabled;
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
    public boolean negatesProjectileDamage() {
        return true;
    }

    @Override
    public void onDamaged(MobEntity mob, DamageSource source, float amount, MobEnhancementData data) {
        if (source.isIn(DamageTypeTags.IS_PROJECTILE) && source.getSource() instanceof PersistentProjectileEntity projectile) {
            Entity owner = projectile.getOwner();
            if (owner != null) {
                double diffX = owner.getX() - mob.getX();
                double diffY = owner.getEyeY() - mob.getEyeY();
                double diffZ = owner.getZ() - mob.getZ();
                projectile.setOwner(mob);
                projectile.setVelocity(diffX, diffY, diffZ, 1.5F, 1.0F);
            } else {
                projectile.setOwner(mob);
                projectile.setVelocity(-projectile.getVelocity().x, projectile.getVelocity().y, -projectile.getVelocity().z);
            }
        }
    }
}
