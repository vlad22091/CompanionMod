package com.vlad22091.companionmod.entity;

import com.vlad22091.companionmod.data.ModAttachments;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.UUID;

public class CompanionEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> DATA_TYPE =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID ownerUUID;
    private CompanionMode mode = CompanionMode.STAY;
    private final CompanionSpeech speech = new CompanionSpeech(this);
    private final CompanionSenses senses = new CompanionSenses(this);
    private final CompanionSelfSenses selfSenses = new CompanionSelfSenses(this);
    /** Чи йшов дощ над компаньйоном минулої перевірки. null = ще не перевіряли. */
    @Nullable
    private Boolean wasRainedOn = null;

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
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new CompanionFollowGoal(this, 1.0, 5.0F, 2.0F));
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

    public CompanionMode getMode() {
        return mode;
    }

    public void setMode(CompanionMode mode) {
        this.mode = mode;
    }

    public CompanionSpeech getSpeech() {
        return speech;
    }

    public CompanionSenses getSenses() {
        return senses;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ownerUUID != null) tag.putUUID("Owner", ownerUUID);
        tag.putString("CompanionType", getCompanionType().getId());
        tag.putString("Mode", mode.name());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) ownerUUID = tag.getUUID("Owner");
        if (tag.contains("CompanionType")) {
            setCompanionType(CompanionType.byId(tag.getString("CompanionType")));
        }
        if (tag.contains("Mode")) {
            mode = CompanionMode.byName(tag.getString("Mode"));
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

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

    /** Удар: репліка про біль або падіння. Вогонь коментує ON_FIRE, смерть коментує DIED. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !level().isClientSide && isAlive() && !source.is(DamageTypeTags.IS_FIRE)) {
            speech.say(source.is(DamageTypeTags.IS_FALL) ? SpeechLine.FALL_DAMAGE : SpeechLine.HURT);
        }
        return result;
    }

    /** Смерть: не остаточна. Ставимо в даних власника час відродження (див. CompanionSpawner.tryRespawn). */
    @Override
    public void die(DamageSource source) {
        boolean alreadyDead = this.dead;
        super.die(source);
        if (alreadyDead || !this.dead || level().isClientSide || ownerUUID == null) return;

        ServerPlayer owner = ((ServerLevel) level()).getServer()
                .getPlayerList().getPlayer(ownerUUID);
        if (owner == null) return; // власник не в мережі: закриємо на кроці 4

        var data = owner.getData(ModAttachments.COMPANION_DATA);
        if (data.companionId().filter(id -> id.equals(getUUID())).isEmpty()) return;

        long now = owner.server.overworld().getGameTime();
        owner.setData(ModAttachments.COMPANION_DATA,
                data.withRespawnAt(now + CompanionSpawner.RESPAWN_DELAY_TICKS));

        speech.notify("companionmod.event.died");
        speech.say(SpeechLine.DIED);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (level().isClientSide || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        if (ownerUUID == null) {
            bindTo(sp); // ТИМЧАСОВО: для компаньйонів, викликаних яйцем чи командою
            speech.notify("companionmod.event.bound");
        } else if (sp.getUUID().equals(ownerUUID)) {
            // ТИМЧАСОВО: правий клік перемикає режим (замінить екран компаньйона)
            mode = (mode == CompanionMode.FOLLOW) ? CompanionMode.STAY : CompanionMode.FOLLOW;
            if (mode == CompanionMode.STAY) getNavigation().stop();
            if (mode == CompanionMode.FOLLOW) {
                speech.notify("companionmod.event.mode.follow");
                speech.say(SpeechLine.MODE_FOLLOW);
            } else {
                speech.notify("companionmod.event.mode.stay");
                speech.say(SpeechLine.MODE_STAY);
            }
        }
        return InteractionResult.sidedSuccess(false);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && ownerUUID != null && tickCount % 20 == 0) {
            updateOwnerLastPos();
            checkWorldEvents();
        }
    }

    /** Раз на секунду: події, на які компаньйон реагує репліками. Порядок = пріоритет. */
    private void checkWorldEvents() {
        selfSenses.tick(); // небезпека для себе, власник, привітання, вільні репліки
        senses.tick();     // погода, час доби, моби

        boolean rainedOn = level().isRainingAt(blockPosition());
        if (wasRainedOn != null && rainedOn && !wasRainedOn) {
            speech.say(SpeechLine.RAIN_START);
        }
        wasRainedOn = rainedOn;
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