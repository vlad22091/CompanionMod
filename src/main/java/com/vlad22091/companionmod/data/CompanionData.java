package com.vlad22091.companionmod.data;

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
        Optional<GlobalPos> lastPos) {

    public static final CompanionData EMPTY =
            new CompanionData(Optional.empty(), Optional.empty(), Optional.empty());

    public static final MapCodec<CompanionData> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            CompanionType.CODEC.optionalFieldOf("type").forGetter(CompanionData::type),
            UUIDUtil.CODEC.optionalFieldOf("companion_id").forGetter(CompanionData::companionId),
            GlobalPos.CODEC.optionalFieldOf("last_pos").forGetter(CompanionData::lastPos)
    ).apply(i, CompanionData::new));

    /** Гравець уже обрав/отримав компаньйона. */
    public boolean hasCompanion() {
        return type.isPresent();
    }

    public CompanionData withType(CompanionType newType) {
        return new CompanionData(Optional.of(newType), companionId, lastPos);
    }

    public CompanionData withCompanion(UUID id, GlobalPos pos) {
        return new CompanionData(type, Optional.of(id), Optional.of(pos));
    }

    public CompanionData withLastPos(GlobalPos pos) {
        return new CompanionData(type, companionId, Optional.of(pos));
    }
}