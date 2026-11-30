package com.vlad22091.companionmod.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import com.vlad22091.companionmod.data.ModAttachments;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.UUID;

public class CompanionEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> DATA_TYPE =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.INT);

    public CompanionEntity(EntityType<? extends CompanionEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TYPE, 0);
    }

    public CompanionType getCompanionType() {
        return CompanionType.byOrdinal(this.entityData.get(DATA_TYPE));
    }

    public void setCompanionType(CompanionType type) {
        this.entityData.set(DATA_TYPE, type.ordinal());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ownerUUID != null) tag.putUUID("Owner", ownerUUID);
        tag.putString("CompanionType", getCompanionType().getId());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) ownerUUID = tag.getUUID("Owner");
        if (tag.contains("CompanionType")) {
            setCompanionType(CompanionType.byId(tag.getString("CompanionType")));
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
    @Nullable
    private UUID ownerUUID;

    @Nullable
    public UUID getOwnerUUID() {
        return ownerUUID;
    }

    @Nullable
    public Player getOwner() {
        return ownerUUID == null ? null : level().getPlayerByUUID(ownerUUID);
    }

    /** Прив'язує компаньйона до гравця і записує зв'язок у дані гравця. */
    public void bindTo(ServerPlayer player) {
        var data = player.getData(ModAttachments.COMPANION_DATA);

        // Прибираємо старого компаньйона, якщо він завантажений
        data.companionId().ifPresent(oldId -> {
            if (oldId.equals(getUUID())) return;
            for (ServerLevel lvl : player.server.getAllLevels()) {
                Entity old = lvl.getEntity(oldId);
                if (old != null) old.discard();
            }
        });

        this.ownerUUID = player.getUUID();
        player.setData(ModAttachments.COMPANION_DATA,
                data.withCompanion(getUUID(), GlobalPos.of(level().dimension(), blockPosition())));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!level().isClientSide && player instanceof ServerPlayer sp && ownerUUID == null) {
            bindTo(sp); // ТИМЧАСОВО
            sp.sendSystemMessage(Component.literal("Компаньйона прив'язано"));
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && ownerUUID != null && tickCount % 20 == 0) {
            updateOwnerLastPos();
        }
    }

    private void updateOwnerLastPos() {
        ServerPlayer owner = ((ServerLevel) level()).getServer()
                .getPlayerList().getPlayer(ownerUUID);
        if (owner == null) return;

        var data = owner.getData(ModAttachments.COMPANION_DATA);
        if (data.companionId().filter(id -> id.equals(getUUID())).isEmpty()) return;

        GlobalPos pos = GlobalPos.of(level().dimension(), blockPosition());
        if (data.lastPos().filter(pos::equals).isPresent()) return;

        owner.setData(ModAttachments.COMPANION_DATA, data.withLastPos(pos));
    }
}