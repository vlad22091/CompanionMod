package com.vlad22091.companionmod;

import com.vlad22091.companionmod.data.ModAttachments;
import com.vlad22091.companionmod.network.OpenSelectionPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = CompanionMod.MODID)
public class PlayerEvents {

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (player.getData(ModAttachments.COMPANION_DATA.get()).hasCompanion()) {
            // Відновлення після смерті/вигрузки: крок 1e.
            return;
        }

        // Компаньйона нема: просимо клієнт відкрити меню вибору
        PacketDistributor.sendToPlayer(player, OpenSelectionPayload.INSTANCE);
    }
}