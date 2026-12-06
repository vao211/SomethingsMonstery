package vao.somethings.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.Text;
import vao.somethings.rank.MobRank;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MobEnhancementData {
    public static final Codec<MobEnhancementData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("rank", MobRank.UNDECIDED.name()).forGetter(d -> d.rank.name()),
            Codec.STRING.listOf().optionalFieldOf("abilities", List.of()).forGetter(d -> d.abilityIds),
            Codec.BOOL.optionalFieldOf("healthIncreased", false).forGetter(d -> d.healthIncreased),
            Codec.BOOL.optionalFieldOf("titleSet", false).forGetter(d -> d.titleSet),
            Codec.BOOL.optionalFieldOf("undyingUsed", false).forGetter(d -> d.undyingUsed)
    ).apply(instance, (rankName, abilities, healthIncreased, titleSet, undyingUsed) ->
            new MobEnhancementData(MobRank.fromName(rankName), new ArrayList<>(abilities), healthIncreased, titleSet, undyingUsed)
    ));

    // Sync only rank and ability IDs to client (for distant name tag visibility / client hooks)
    public static final PacketCodec<RegistryByteBuf, MobEnhancementData> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, d -> d.rank.name(),
            PacketCodecs.STRING.collect(PacketCodecs.toList()), d -> d.abilityIds,
            (rankName, abilities) -> new MobEnhancementData(MobRank.fromName(rankName), new ArrayList<>(abilities), false, false, false)
    );

    private MobRank rank;
    private final List<String> abilityIds;
    private boolean healthIncreased;
    private boolean titleSet;
    private boolean undyingUsed;

    // Runtime-only per-entity state (never shared across entities)
    private transient Map<String, Long> nextUseTimeMap;
    private transient ServerBossBar bossBar;
    private transient int evaluationDelayTicks = 0;

    public MobEnhancementData() {
        this(MobRank.UNDECIDED, new ArrayList<>(), false, false, false);
    }

    public MobEnhancementData(MobRank rank, List<String> abilityIds, boolean healthIncreased, boolean titleSet, boolean undyingUsed) {
        this.rank = rank != null ? rank : MobRank.UNDECIDED;
        this.abilityIds = new ArrayList<>(abilityIds);
        this.healthIncreased = healthIncreased;
        this.titleSet = titleSet;
        this.undyingUsed = undyingUsed;
    }

    public MobRank getRank() {
        return rank;
    }

    public void setRank(MobRank rank) {
        this.rank = rank != null ? rank : MobRank.NONE;
        if (this.bossBar != null) {
            this.bossBar.setColor(this.rank.getBossBarColor());
        }
    }

    public List<String> getAbilityIds() {
        return abilityIds;
    }

    public void setAbilityIds(List<String> ids) {
        this.abilityIds.clear();
        this.abilityIds.addAll(ids);
    }

    public void clearAbilities() {
        this.abilityIds.clear();
    }

    public boolean isHealthIncreased() {
        return healthIncreased;
    }

    public void setHealthIncreased(boolean healthIncreased) {
        this.healthIncreased = healthIncreased;
    }

    public boolean isTitleSet() {
        return titleSet;
    }

    public void setTitleSet(boolean titleSet) {
        this.titleSet = titleSet;
    }

    public boolean isUndyingUsed() {
        return undyingUsed;
    }

    public void setUndyingUsed(boolean undyingUsed) {
        this.undyingUsed = undyingUsed;
    }

    public long getNextUseTime(String abilityId, long defaultInitialTime) {
        if (nextUseTimeMap == null) {
            nextUseTimeMap = new HashMap<>();
        }
        return nextUseTimeMap.getOrDefault(abilityId, defaultInitialTime);
    }

    public void setNextUseTime(String abilityId, long nextTime) {
        if (nextUseTimeMap == null) {
            nextUseTimeMap = new HashMap<>();
        }
        nextUseTimeMap.put(abilityId, nextTime);
    }

    public ServerBossBar getOrCreateBossBar(Text name) {
        if (this.bossBar == null) {
            this.bossBar = new ServerBossBar(name, this.rank.getBossBarColor(), BossBar.Style.PROGRESS);
        }
        return this.bossBar;
    }

    public ServerBossBar getBossBarNullable() {
        return this.bossBar;
    }

    public int getEvaluationDelayTicks() {
        return evaluationDelayTicks;
    }

    public void incrementEvaluationDelayTicks() {
        this.evaluationDelayTicks++;
    }
}
