package vao.somethings;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vao.somethings.command.SummonRankCommands;
import vao.somethings.config.ConfigManager;
import vao.somethings.core.MobEnhancementManager;
import vao.somethings.data.AbilityBlacklistManager;
import vao.somethings.data.ModAttachments;
import vao.somethings.register.ModBlocks;

public class SomethingsMonstery implements ModInitializer {
    public static final String MOD_ID = "somethingsmonstery";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ConfigManager.load();
        ModAttachments.init();
        ModBlocks.init();
        MobEnhancementManager.init();
        SummonRankCommands.init();
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new AbilityBlacklistManager());

        LOGGER.info("SomethingsMonstery initialized (activation delay: {} min).", ConfigManager.get().activationDelayMinutes);
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
