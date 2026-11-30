package com.vlad22091.companionmod;

import com.vlad22091.companionmod.data.CompanionData;
import com.vlad22091.companionmod.data.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import com.vlad22091.companionmod.entity.CompanionEntity;
import com.vlad22091.companionmod.entity.CompanionType;
import com.vlad22091.companionmod.entity.ModEntities;

@EventBusSubscriber(modid = CompanionMod.MODID)
public class PlayerEvents {

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        CompanionData data = player.getData(ModAttachments.COMPANION_DATA.get());
        if (data.hasCompanion()) {
            // Компаньйон уже був виданий раніше. Відновлення після смерті/вигрузки: крок 1e.
            return;
        }

        // Поки завжди кіт; у кроці 1d тут буде вибір гравця.
        // Тип записуємо ДО bindTo, бо bindTo читає дані гравця.
        player.setData(ModAttachments.COMPANION_DATA.get(), data.withType(CompanionType.CAT));

        CompanionEntity companion = ModEntities.COMPANION.get().create(level);
        if (companion == null) {
            return;
        }
        companion.setCompanionType(CompanionType.CAT); // <-- підстав реальну назву сеттера

        // Місце за 2 блоки перед гравцем, обличчям до нього
        BlockPos pos = player.blockPosition().relative(player.getDirection(), 2);
        companion.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                player.getYRot() + 180.0F, 0.0F);

        // Якщо там стіна чи блок, ставимо на місце гравця
        if (!level.noCollision(companion)) {
            companion.moveTo(player.getX(), player.getY(), player.getZ(),
                    player.getYRot() + 180.0F, 0.0F);
        }

        level.addFreshEntity(companion);
        companion.bindTo(player);
    }
}