package vao.somethings.ability.active;

import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import vao.somethings.ability.Ability;
import vao.somethings.ability.AbilitySubType;
import vao.somethings.ability.AbilityType;
import vao.somethings.config.ConfigManager;
import vao.somethings.config.ModConfig;
import vao.somethings.data.MobEnhancementData;

public class AlchemistAbility implements Ability {
    @Override
    public String getId() {
        return "alchemist";
    }

    @Override
    public String getDisplayName() {
        return ConfigManager.get().alchemist.name;
    }

    @Override
    public boolean isEnabled() {
        return !ConfigManager.get().alchemist.disabled;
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

        ModConfig.AlchemistConfig cfg = ConfigManager.get().alchemist;
        Vec3d velocity = target.getVelocity();
        double dx = target.getX() + velocity.x - mob.getX();
        double dy = target.getEyeY() - 1.100000023841858D - mob.getY();
        double dz = target.getZ() + velocity.z - mob.getZ();
        float dist = MathHelper.sqrt((float) (dx * dx + dz * dz));

        RegistryEntry<Potion> potion = target.hasInvertedHealingAndHarm()
                ? (cfg.useStrongHealing ? Potions.STRONG_HEALING : Potions.HEALING)
                : (cfg.useStrongHarming ? Potions.STRONG_HARMING : Potions.HARMING);

        PotionEntity potionEntity = new PotionEntity(mob.getWorld(), mob);
        potionEntity.setItem(PotionContentsComponent.createStack(Items.SPLASH_POTION, potion));
        potionEntity.setPitch(potionEntity.getPitch() - 20.0F);
        potionEntity.setVelocity(dx, dy + dist * 0.2F, dz, 0.75F, 8.0F);
        mob.getWorld().spawnEntity(potionEntity);

        data.setNextUseTime(getId(), time + cfg.cooldown);
    }
}
