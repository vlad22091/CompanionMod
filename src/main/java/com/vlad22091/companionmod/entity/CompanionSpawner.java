package com.vlad22091.companionmod.entity;

import com.vlad22091.companionmod.data.CompanionData;
import com.vlad22091.companionmod.data.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class CompanionSpawner {

    /** Створює компаньйона вказаного типу біля гравця. false, якщо компаньйон у гравця вже є. */
    public static boolean spawnFor(ServerPlayer player, CompanionType type) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }

        CompanionData data = player.getData(ModAttachments.COMPANION_DATA.get());
        if (data.hasCompanion()) {
            return false; // захист від підробленого пакета
        }

        CompanionEntity companion = ModEntities.COMPANION.get().create(level);
        if (companion == null) {
            return false;
        }

        // Тип у даних гравця пишемо ДО bindTo, бо bindTo читає дані гравця
        player.setData(ModAttachments.COMPANION_DATA.get(), data.withType(type));
        companion.setCompanionType(type); // <-- твоя реальна назва сеттера, як у PlayerEvents

        BlockPos pos = player.blockPosition().relative(player.getDirection(), 2);
        companion.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                player.getYRot() + 180.0F, 0.0F);
        if (!level.noCollision(companion)) {
            companion.moveTo(player.getX(), player.getY(), player.getZ(),
                    player.getYRot() + 180.0F, 0.0F);
        }

        level.addFreshEntity(companion);
        companion.bindTo(player);
        return true;
    }
}