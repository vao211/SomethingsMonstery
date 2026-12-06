package vao.somethings.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.NbtCompoundArgumentType;
import net.minecraft.command.argument.RegistryEntryReferenceArgumentType;
import net.minecraft.command.argument.Vec3ArgumentType;
import net.minecraft.command.suggestion.SuggestionProviders;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import vao.somethings.core.MobEnhancementManager;
import vao.somethings.rank.MobRank;

public final class SummonRankCommands {
    private static final SimpleCommandExceptionType FAILED_EXCEPTION = new SimpleCommandExceptionType(Text.translatable("commands.summon.failed"));
    private static final SimpleCommandExceptionType FAILED_UUID_EXCEPTION = new SimpleCommandExceptionType(Text.translatable("commands.summon.failed.uuid"));
    private static final SimpleCommandExceptionType INVALID_POSITION_EXCEPTION = new SimpleCommandExceptionType(Text.translatable("commands.summon.invalidPosition"));

    private SummonRankCommands() {
    }

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            registerForRank(dispatcher, registryAccess, "summon_elite", MobRank.ELITE);
            registerForRank(dispatcher, registryAccess, "summon_ultra", MobRank.ULTRA);
            registerForRank(dispatcher, registryAccess, "summon_eldritch", MobRank.ELDRITCH);
        });
    }

    private static void registerForRank(
            CommandDispatcher<ServerCommandSource> dispatcher,
            CommandRegistryAccess registryAccess,
            String literal,
            MobRank rank
    ) {
        dispatcher.register(
                CommandManager.literal(literal)
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("entity", RegistryEntryReferenceArgumentType.registryEntry(registryAccess, RegistryKeys.ENTITY_TYPE))
                                .suggests(SuggestionProviders.SUMMONABLE_ENTITIES)
                                .executes(ctx -> execute(
                                        ctx.getSource(),
                                        RegistryEntryReferenceArgumentType.getSummonableEntityType(ctx, "entity"),
                                        ctx.getSource().getPosition(),
                                        new NbtCompound(),
                                        true,
                                        rank
                                ))
                                .then(CommandManager.argument("pos", Vec3ArgumentType.vec3())
                                        .executes(ctx -> execute(
                                                ctx.getSource(),
                                                RegistryEntryReferenceArgumentType.getSummonableEntityType(ctx, "entity"),
                                                Vec3ArgumentType.getVec3(ctx, "pos"),
                                                new NbtCompound(),
                                                true,
                                                rank
                                        ))
                                        .then(CommandManager.argument("nbt", NbtCompoundArgumentType.nbtCompound())
                                                .executes(ctx -> execute(
                                                        ctx.getSource(),
                                                        RegistryEntryReferenceArgumentType.getSummonableEntityType(ctx, "entity"),
                                                        Vec3ArgumentType.getVec3(ctx, "pos"),
                                                        NbtCompoundArgumentType.getNbtCompound(ctx, "nbt"),
                                                        false,
                                                        rank
                                                ))
                                        )
                                )
                        )
        );
    }

    private static int execute(
            ServerCommandSource source,
            RegistryEntry.Reference<EntityType<?>> entityType,
            Vec3d pos,
            NbtCompound nbt,
            boolean initialize,
            MobRank rank
    ) throws CommandSyntaxException {
        BlockPos blockPos = BlockPos.ofFloored(pos);
        if (!World.isValid(blockPos)) {
            throw INVALID_POSITION_EXCEPTION.create();
        }
        NbtCompound copy = nbt.copy();
        copy.putString("id", entityType.registryKey().getValue().toString());
        ServerWorld world = source.getWorld();
        Entity entity = EntityType.loadEntityWithPassengers(copy, world, e -> {
            e.refreshPositionAndAngles(pos.x, pos.y, pos.z, e.getYaw(), e.getPitch());
            return e;
        });
        if (entity == null) {
            throw FAILED_EXCEPTION.create();
        }
        if (entity instanceof MobEntity mob) {
            if (initialize) {
                mob.initialize(world, world.getLocalDifficulty(mob.getBlockPos()), SpawnReason.COMMAND, null);
            }
            MobEnhancementManager.forceRank(mob, rank);
        }
        if (!world.spawnNewEntityAndPassengers(entity)) {
            throw FAILED_UUID_EXCEPTION.create();
        }
        source.sendFeedback(() -> Text.translatable("commands.summon.success", entity.getDisplayName()), true);
        return 1;
    }
}
