package vao.somethings.data;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.mob.MobEntity;
import vao.somethings.SomethingsMonstery;
import vao.somethings.rank.MobRank;

@SuppressWarnings("UnstableApiUsage")
public final class ModAttachments {
    public static final AttachmentType<MobEnhancementData> MOB_ENHANCEMENT = AttachmentRegistry.create(
            SomethingsMonstery.id("mob_enhancement"),
            builder -> builder
                    .initializer(MobEnhancementData::new)
                    .persistent(MobEnhancementData.CODEC)
                    .syncWith(MobEnhancementData.PACKET_CODEC, AttachmentSyncPredicate.all())
    );

    private ModAttachments() {
    }

    public static void init() {
        // Trigger static initialization
    }

    public static MobEnhancementData get(MobEntity mob) {
        return mob.getAttachedOrCreate(MOB_ENHANCEMENT);
    }

    public static MobRank getRank(MobEntity mob) {
        MobEnhancementData data = mob.getAttached(MOB_ENHANCEMENT);
        return data != null ? data.getRank() : MobRank.UNDECIDED;
    }

    public static void sync(MobEntity mob, MobEnhancementData data) {
        mob.setAttached(MOB_ENHANCEMENT, data);
    }
}
