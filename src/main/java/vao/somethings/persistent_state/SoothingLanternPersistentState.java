package vao.somethings.persistent_state;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;

public class SoothingLanternPersistentState extends PersistentState {
    private static final String STATE_KEY = "somethingsmonstery_soothing_lantern_chunks";
    private final Map<String, ChunkPos> soothingLanternChunks = new HashMap<>();

    public static SoothingLanternPersistentState readNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        SoothingLanternPersistentState state = new SoothingLanternPersistentState();
        NbtCompound contents = tag.getCompound("contents");
        for (String key : contents.getKeys()) {
            state.soothingLanternChunks.put(key, new ChunkPos(contents.getLong(key)));
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound contents = new NbtCompound();
        soothingLanternChunks.forEach((key, chunkPos) -> contents.putLong(key, chunkPos.toLong()));
        nbt.put("contents", contents);
        return nbt;
    }

    public void addChunkPos(ServerWorld world, BlockPos pos) {
        soothingLanternChunks.put(pos.toShortString(), new ChunkPos(pos));
        markDirty();
    }

    public void removeChunkPos(BlockPos pos) {
        if (soothingLanternChunks.remove(pos.toShortString()) != null) {
            markDirty();
        }
    }

    public boolean containsChunk(ChunkPos chunkPos) {
        return soothingLanternChunks.containsValue(chunkPos);
    }

    public static SoothingLanternPersistentState get(ServerWorld world) {
        PersistentState.Type<SoothingLanternPersistentState> type = new PersistentState.Type<>(
                SoothingLanternPersistentState::new,
                SoothingLanternPersistentState::readNbt,
                null
        );
        return world.getPersistentStateManager().getOrCreate(type, STATE_KEY);
    }
}
