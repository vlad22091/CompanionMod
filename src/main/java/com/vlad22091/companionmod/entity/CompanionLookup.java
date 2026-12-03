package com.vlad22091.companionmod.entity;

import com.vlad22091.companionmod.data.ModAttachments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;
import java.util.UUID;

/** Знаходить завантаженого живого компаньйона гравця (у будь-якому вимірі). */
public final class CompanionLookup {

    private CompanionLookup() {}

    @Nullable
    public static CompanionEntity find(ServerPlayer player) {
        var data = player.getData(ModAttachments.COMPANION_DATA);
        if (data.companionId().isEmpty()) return null;
        UUID id = data.companionId().get();

        for (ServerLevel level : player.server.getAllLevels()) {
            Entity entity = level.getEntity(id);
            if (entity instanceof CompanionEntity companion && companion.isAlive()) {
                return companion;
            }
        }
        return null;
    }
}