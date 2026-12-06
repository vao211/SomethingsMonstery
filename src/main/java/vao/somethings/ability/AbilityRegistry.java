package vao.somethings.ability;

import net.minecraft.entity.EntityType;
import vao.somethings.ability.active.AlchemistAbility;
import vao.somethings.ability.active.BurningAbility;
import vao.somethings.ability.active.DrowningAbility;
import vao.somethings.ability.active.LethargicAbility;
import vao.somethings.ability.active.SprinterAbility;
import vao.somethings.ability.active.StarvingAbility;
import vao.somethings.ability.passive.BerserkAbility;
import vao.somethings.ability.passive.DeflectorAbility;
import vao.somethings.ability.passive.LifestealAbility;
import vao.somethings.ability.passive.RegeneratingAbility;
import vao.somethings.ability.passive.ResistantAbility;
import vao.somethings.ability.passive.RustAbility;
import vao.somethings.ability.passive.SpeedsterAbility;
import vao.somethings.ability.passive.UndyingAbility;
import vao.somethings.ability.passive.WitheringAbility;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

public final class AbilityRegistry {
    public static final Random RANDOM = new Random();
    private static final Map<String, Ability> ABILITIES = new LinkedHashMap<>();
    private static final Map<String, List<EntityType<?>>> ABILITY_BLACKLIST = new HashMap<>();

    static {
        // Active Offensive (5)
        register(new AlchemistAbility());
        register(new BurningAbility());
        register(new DrowningAbility());
        register(new LethargicAbility());
        register(new StarvingAbility());

        // Active Defensive (1)
        register(new SprinterAbility());

        // Passive Defensive (5)
        register(new DeflectorAbility());
        register(new RegeneratingAbility());
        register(new ResistantAbility());
        register(new UndyingAbility());
        register(new WitheringAbility());

        // Passive Offensive (4)
        register(new BerserkAbility());
        register(new LifestealAbility());
        register(new RustAbility());
        register(new SpeedsterAbility());
    }

    private AbilityRegistry() {
    }

    public static void register(Ability ability) {
        ABILITIES.put(ability.getId(), ability);
    }

    public static Optional<Ability> getById(String id) {
        return Optional.ofNullable(ABILITIES.get(id));
    }

    public static List<Ability> getAll() {
        return new ArrayList<>(ABILITIES.values());
    }

    public static void setBlacklist(String abilityId, List<EntityType<?>> entityTypes) {
        ABILITY_BLACKLIST.put(abilityId.toLowerCase(), entityTypes);
    }

    public static void clearBlacklists() {
        ABILITY_BLACKLIST.clear();
    }

    public static List<String> pickRandomAbilityIds(int count, EntityType<?> entityType) {
        if (count <= 0) {
            return List.of();
        }
        List<Ability> pool = new ArrayList<>();
        for (Ability ability : ABILITIES.values()) {
            if (!ability.isEnabled()) {
                continue;
            }
            List<EntityType<?>> blocked = ABILITY_BLACKLIST.get(ability.getId());
            if (blocked != null && blocked.contains(entityType)) {
                continue;
            }
            pool.add(ability);
        }
        Collections.shuffle(pool, RANDOM);
        int actualCount = Math.min(count, pool.size());
        List<String> selected = new ArrayList<>(actualCount);
        for (int i = 0; i < actualCount; i++) {
            selected.add(pool.get(i).getId());
        }
        return selected;
    }

    public static List<Ability> resolve(List<String> ids) {
        List<Ability> result = new ArrayList<>(ids.size());
        for (String id : ids) {
            Ability ability = ABILITIES.get(id);
            if (ability != null && ability.isEnabled()) {
                result.add(ability);
            }
        }
        return result;
    }
}
