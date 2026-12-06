package vao.somethings.config;

import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ModConfig {

    /**
     * World time delay (in minutes) before mob enhancement becomes active.
     * Default: 120 minutes (2 hours = 144,000 ticks).
     */
    public double activationDelayMinutes = 120.0;

    /**
     * Mobs in this list will NEVER be enhanced (Whitelist / Excluded mobs).
     * Stored as entity type identifiers, e.g. "minecraft:creeper".
     */
    public List<String> whitelist = new ArrayList<>();

    /**
     * Non-hostile mobs in this list CAN be enhanced (Addition List).
     * Stored as entity type identifiers, e.g. "minecraft:iron_golem".
     */
    public List<String> additionList = new ArrayList<>();

    // Spawn rates (0.0 to 1.0)
    public double eliteSpawnRate = 0.01;
    public double ultraSpawnRate = 0.001;
    public double eldritchSpawnRate = 0.0001;

    // Health multipliers (applied via ADD_MULTIPLIED_TOTAL after other mods)
    public double eliteHealthMultiplier = 4.0;
    public double ultraHealthMultiplier = 6.0;
    public double eldritchHealthMultiplier = 8.0;

    // XP multipliers
    public int eliteXpMultiplier = 4;
    public int ultraXpMultiplier = 6;
    public int eldritchXpMultiplier = 8;

    // Modifier counts per rank
    public int eliteMinModifiers = 2;
    public int eliteMaxModifiers = 4;
    public int ultraMinModifiers = 5;
    public int ultraMaxModifiers = 8;
    public int eldritchMinModifiers = 9;
    public int eldritchMaxModifiers = 12;

    // General toggles
    public boolean enhanceHostileMobs = true;
    public boolean enhanceNeutralMobs = true;
    public boolean ignoreNamedMobs = true;
    public boolean turnOffTitles = false;
    public boolean genericTitles = false;
    public boolean turnOffBossBars = false;
    public boolean crosshairBossBars = true;
    public boolean turnOnGlowingMobs = false;
    public boolean disableLootDrops = false;
    public boolean onlyDropLootIfKilledByPlayers = true;
    public boolean combinedLootDrop = true;
    public boolean distantVisibleNameTags = false;

    // Kept ability configs (15 abilities)
    public AlchemistConfig alchemist = new AlchemistConfig();
    public BerserkConfig berserk = new BerserkConfig();
    public BurningConfig burning = new BurningConfig();
    public DeflectorConfig deflector = new DeflectorConfig();
    public DrowningConfig drowning = new DrowningConfig();
    public LethargicConfig lethargic = new LethargicConfig();
    public LifestealConfig lifesteal = new LifestealConfig();
    public RegeneratingConfig regenerating = new RegeneratingConfig();
    public ResistantConfig resistant = new ResistantConfig();
    public RustConfig rust = new RustConfig();
    public SpeedsterConfig speedster = new SpeedsterConfig();
    public SprinterConfig sprinter = new SprinterConfig();
    public StarvingConfig starving = new StarvingConfig();
    public UndyingConfig undying = new UndyingConfig();
    public WitheringConfig withering = new WitheringConfig();

    // Transient lookup caches for fast runtime checks
    private transient Set<String> whitelistCache;
    private transient Set<String> additionListCache;

    public void rebuildCaches() {
        if (whitelist == null) whitelist = new ArrayList<>();
        if (additionList == null) additionList = new ArrayList<>();
        whitelistCache = new HashSet<>(whitelist);
        additionListCache = new HashSet<>(additionList);
        ensureAbilityConfigsNotNull();
    }

    private void ensureAbilityConfigsNotNull() {
        if (alchemist == null) alchemist = new AlchemistConfig();
        if (berserk == null) berserk = new BerserkConfig();
        if (burning == null) burning = new BurningConfig();
        if (deflector == null) deflector = new DeflectorConfig();
        if (drowning == null) drowning = new DrowningConfig();
        if (lethargic == null) lethargic = new LethargicConfig();
        if (lifesteal == null) lifesteal = new LifestealConfig();
        if (regenerating == null) regenerating = new RegeneratingConfig();
        if (resistant == null) resistant = new ResistantConfig();
        if (rust == null) rust = new RustConfig();
        if (speedster == null) speedster = new SpeedsterConfig();
        if (sprinter == null) sprinter = new SprinterConfig();
        if (starving == null) starving = new StarvingConfig();
        if (undying == null) undying = new UndyingConfig();
        if (withering == null) withering = new WitheringConfig();
    }

    public long getActivationDelayTicks() {
        if (activationDelayMinutes <= 0.0) {
            return 0L;
        }
        return Math.round(activationDelayMinutes * 60.0 * 20.0);
    }

    public boolean isWhitelisted(EntityType<?> entityType) {
        if (whitelistCache == null) rebuildCaches();
        Identifier id = Registries.ENTITY_TYPE.getId(entityType);
        return whitelistCache.contains(id.toString());
    }

    public boolean isInAdditionList(EntityType<?> entityType) {
        if (additionListCache == null) rebuildCaches();
        Identifier id = Registries.ENTITY_TYPE.getId(entityType);
        return additionListCache.contains(id.toString());
    }

    public ModConfig copy() {
        return ConfigManager.GSON.fromJson(ConfigManager.GSON.toJson(this), ModConfig.class);
    }

    // --- Ability Config Classes ---

    public static class AlchemistConfig {
        public String name = "Alchemist";
        public boolean disabled = false;
        public long cooldown = 200;
        public boolean useStrongHealing = false;
        public boolean useStrongHarming = false;
    }

    public static class BerserkConfig {
        public String name = "Berserk";
        public boolean disabled = false;
        public int amplifier = 1;
    }

    public static class BurningConfig {
        public String name = "Burning";
        public boolean disabled = false;
        public long cooldown = 500;
        public int fireDuration = 6;
    }

    public static class DeflectorConfig {
        public String name = "Deflector";
        public boolean disabled = false;
    }

    public static class DrowningConfig {
        public String name = "Drowning";
        public boolean disabled = false;
        public float drowningDamage = 0.010f;
        public int waterBreathingDuration = 100;
    }

    public static class LethargicConfig {
        public String name = "Lethargic";
        public boolean disabled = false;
        public long cooldown = 250;
        public int duration = 100;
        public int amplifier = 0;
    }

    public static class LifestealConfig {
        public String name = "Lifesteal";
        public boolean disabled = false;
        public double lifestealHealProportion = 1.0;
    }

    public static class RegeneratingConfig {
        public String name = "Regenerating";
        public boolean disabled = false;
        public float healAmount = 0.025f;
    }

    public static class ResistantConfig {
        public String name = "Resistant";
        public boolean disabled = false;
        public int amplifier = 0;
    }

    public static class RustConfig {
        public String name = "Rust";
        public boolean disabled = false;
        public int equipmentDamage = 30;
    }

    public static class SpeedsterConfig {
        public String name = "Speedster";
        public boolean disabled = false;
        public int amplifier = 2;
    }

    public static class SprinterConfig {
        public String name = "Sprinter";
        public boolean disabled = false;
        public long cooldown = 600;
        public int duration = 100;
        public int amplifier = 4;
    }

    public static class StarvingConfig {
        public String name = "Starving";
        public boolean disabled = false;
        public long cooldown = 250;
        public int duration = 200;
        public int amplifier = 0;
    }

    public static class UndyingConfig {
        public String name = "Undying";
        public boolean disabled = false;
        public int regenerationDuration = 900;
        public int regenerationAmplifier = 1;
        public int absorptionDuration = 1200;
        public int absorptionAmplifier = 5;
        public int fireResistanceDuration = 800;
    }

    public static class WitheringConfig {
        public String name = "Withering";
        public boolean disabled = false;
        public int duration = 100;
        public int amplifier = 0;
    }
}
