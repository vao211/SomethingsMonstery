package vao.somethings.data;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.resource.JsonDataLoader;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.profiler.Profiler;
import vao.somethings.SomethingsMonstery;
import vao.somethings.ability.AbilityRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AbilityBlacklistManager extends JsonDataLoader implements IdentifiableResourceReloadListener {
    public AbilityBlacklistManager() {
        super(new Gson(), "ability_blacklist");
    }

    @Override
    public Identifier getFabricId() {
        return SomethingsMonstery.id("ability_blacklist");
    }

    @Override
    protected void apply(Map<Identifier, JsonElement> prepared, ResourceManager manager, Profiler profiler) {
        AbilityRegistry.clearBlacklists();
        prepared.forEach((id, element) -> {
            try {
                JsonObject obj = element.getAsJsonObject();
                String name = obj.get("name").getAsString().toLowerCase();
                List<EntityType<?>> blocked = new ArrayList<>();
                for (JsonElement entry : obj.getAsJsonArray("entities")) {
                    Identifier entityId = Identifier.tryParse(entry.getAsString());
                    if (entityId != null && Registries.ENTITY_TYPE.containsId(entityId)) {
                        blocked.add(Registries.ENTITY_TYPE.get(entityId));
                    }
                }
                AbilityRegistry.setBlacklist(name, blocked);
            } catch (Exception e) {
                SomethingsMonstery.LOGGER.warn("Failed to parse ability blacklist {}", id, e);
            }
        });
    }
}
