package com.vlad22091.companionmod.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.vlad22091.companionmod.entity.CompanionType;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;

import java.util.Optional;
import java.util.UUID;

public record CompanionData(
        Optional<CompanionType> type,
        Optional<UUID> companionId,
        Optional<GlobalPos> lastPos,
        long respawnAt) {

    public static final long NO_RESPAWN = -1L;

    public static final CompanionData EMPTY =
            new CompanionData(Optional.empty(), Optional.empty(), Optional.empty(), NO_RESPAWN);

    public static final MapCodec<CompanionData> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            CompanionType.CODEC.optionalFieldOf("type").forGetter(CompanionData::type),
            UUIDUtil.CODEC.optionalFieldOf("companion_id").forGetter(CompanionData::companionId),
            GlobalPos.CODEC.optionalFieldOf("last_pos").forGetter(CompanionData::lastPos),
            Codec.LONG.optionalFieldOf("respawn_at", NO_RESPAWN).forGetter(CompanionData::respawnAt)
    ).apply(i, CompanionData::new));

    /** Гравець уже обрав/отримав компаньйона. */
    public boolean hasCompanion() {
        return type.isPresent();
    }

    /** Компаньйон загинув і чекає на відродження. */
    public boolean isAwaitingRespawn() {
        return respawnAt != NO_RESPAWN;
    }

    public CompanionData withType(CompanionType newType) {
        return new CompanionData(Optional.of(newType), companionId, lastPos, respawnAt);
    }

    /** Новий компаньйон прив'язаний: очікування відродження скасовується. */
    public CompanionData withCompanion(UUID id, GlobalPos pos) {
        return new CompanionData(type, Optional.of(id), Optional.of(pos), NO_RESPAWN);
    }

    public CompanionData withLastPos(GlobalPos pos) {
        return new CompanionData(type, companionId, Optional.of(pos), respawnAt);
    }

    public CompanionData withRespawnAt(long gameTime) {
        return new CompanionData(type, companionId, lastPos, gameTime);
    }
}