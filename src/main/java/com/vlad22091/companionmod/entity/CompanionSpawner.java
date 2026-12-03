package com.vlad22091.companionmod.entity;

import com.vlad22091.companionmod.OwnerEvents;
import com.vlad22091.companionmod.data.CompanionData;
import com.vlad22091.companionmod.data.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.Heightmap;

public class CompanionSpawner {

    /** Затримка відродження: 5 секунд. */
    public static final long RESPAWN_DELAY_TICKS = 100L;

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
        companion.setCompanionType(type);

        BlockPos pos = player.blockPosition().relative(player.getDirection(), 2);
        companion.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                player.getYRot() + 180.0F, 0.0F);
        if (!level.noCollision(companion)) {
            companion.moveTo(player.getX(), player.getY(), player.getZ(),
                    player.getYRot() + 180.0F, 0.0F);
        }

        level.addFreshEntity(companion);
        companion.bindTo(player);
        // Знайомство скаже сам компаньйон приблизно за секунду (CompanionSelfSenses)
        OwnerEvents.queueFirstGreeting(player.getUUID());
        return true;
    }

    /**
     * Відроджує загиблого компаньйона, коли минув час. Дім: ліжко власника (якщо ще стоїть),
     * інакше спавн Оверворлду. Викликається раз на секунду з PlayerEvents.
     */
    public static void tryRespawn(ServerPlayer player) {
        CompanionData data = player.getData(ModAttachments.COMPANION_DATA.get());
        if (!data.hasCompanion() || !data.isAwaitingRespawn()) {
            return;
        }

        MinecraftServer server = player.server;
        if (server.overworld().getGameTime() < data.respawnAt()) {
            return;
        }

        ServerLevel homeLevel = server.overworld();
        BlockPos home = null;

        BlockPos bedPos = player.getRespawnPosition();
        if (bedPos != null) {
            ServerLevel bedLevel = server.getLevel(player.getRespawnDimension());
            if (bedLevel != null && bedLevel.getBlockState(bedPos).is(BlockTags.BEDS)) {
                homeLevel = bedLevel;
                home = bedPos;
            }
        }
        if (home == null) {
            home = homeLevel.getHeightmapPos(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, homeLevel.getSharedSpawnPos());
        }

        CompanionEntity companion = ModEntities.COMPANION.get().create(homeLevel);
        if (companion == null) {
            return; // спробуємо ще раз за секунду
        }
        companion.setCompanionType(data.type().get());
        placeNear(companion, homeLevel, home);
        homeLevel.addFreshEntity(companion);
        companion.bindTo(player); // скидає очікування відродження
        companion.getSpeech().notify("companionmod.event.respawned");
        companion.getSpeech().say(SpeechLine.RESPAWNED);
    }

    private static void placeNear(CompanionEntity companion, ServerLevel level, BlockPos center) {
        for (int dy = 0; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    companion.moveTo(center.getX() + dx + 0.5, center.getY() + dy,
                            center.getZ() + dz + 0.5, 0.0F, 0.0F);
                    if (level.noCollision(companion)) {
                        return;
                    }
                }
            }
        }
        companion.moveTo(center.getX() + 0.5, center.getY() + 1, center.getZ() + 0.5, 0.0F, 0.0F);
    }
}