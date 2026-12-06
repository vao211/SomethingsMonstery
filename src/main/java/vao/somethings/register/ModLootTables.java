package vao.somethings.register;

import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import vao.somethings.SomethingsMonstery;

public final class ModLootTables {
    public static final RegistryKey<LootTable> ELITE_LOOT = RegistryKey.of(RegistryKeys.LOOT_TABLE, SomethingsMonstery.id("entities/elite_loot"));
    public static final RegistryKey<LootTable> ULTRA_LOOT = RegistryKey.of(RegistryKeys.LOOT_TABLE, SomethingsMonstery.id("entities/ultra_loot"));
    public static final RegistryKey<LootTable> ELDRITCH_LOOT = RegistryKey.of(RegistryKeys.LOOT_TABLE, SomethingsMonstery.id("entities/eldritch_loot"));

    private ModLootTables() {
    }
}
