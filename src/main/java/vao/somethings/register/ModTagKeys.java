package vao.somethings.register;

import net.minecraft.entity.EntityType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import vao.somethings.SomethingsMonstery;

public final class ModTagKeys {
    public static final TagKey<EntityType<?>> BLACKLIST = TagKey.of(RegistryKeys.ENTITY_TYPE, SomethingsMonstery.id("blacklist"));
    public static final TagKey<EntityType<?>> ALLOWED = TagKey.of(RegistryKeys.ENTITY_TYPE, SomethingsMonstery.id("allowed"));
    public static final TagKey<EntityType<?>> ALWAYS_ELITE = TagKey.of(RegistryKeys.ENTITY_TYPE, SomethingsMonstery.id("always_elite"));
    public static final TagKey<EntityType<?>> ALWAYS_ULTRA = TagKey.of(RegistryKeys.ENTITY_TYPE, SomethingsMonstery.id("always_ultra"));
    public static final TagKey<EntityType<?>> ALWAYS_ELDRITCH = TagKey.of(RegistryKeys.ENTITY_TYPE, SomethingsMonstery.id("always_eldritch"));

    private ModTagKeys() {
    }
}
