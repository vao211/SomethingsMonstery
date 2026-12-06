package vao.somethings.rank;

import net.minecraft.entity.boss.BossBar;

public enum MobRank {
    UNDECIDED(BossBar.Color.WHITE),
    NONE(BossBar.Color.WHITE),
    ELITE(BossBar.Color.YELLOW),
    ULTRA(BossBar.Color.RED),
    ELDRITCH(BossBar.Color.PURPLE);

    private final BossBar.Color bossBarColor;

    MobRank(BossBar.Color bossBarColor) {
        this.bossBarColor = bossBarColor;
    }

    public BossBar.Color getBossBarColor() {
        return bossBarColor;
    }

    public boolean isEnhanced() {
        return this == ELITE || this == ULTRA || this == ELDRITCH;
    }

    public static MobRank fromName(String name) {
        if (name == null) return UNDECIDED;
        try {
            return MobRank.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNDECIDED;
        }
    }
}
