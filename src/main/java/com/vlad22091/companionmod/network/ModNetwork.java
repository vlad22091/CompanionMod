package com.vlad22091.companionmod.network;

import com.vlad22091.companionmod.CompanionMod;
import com.vlad22091.companionmod.client.ClientPayloadHandler;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = CompanionMod.MODID)
public class ModNetwork {

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                SelectCompanionPayload.TYPE,
                SelectCompanionPayload.STREAM_CODEC,
                SelectCompanionPayload::handle);

        registrar.playToClient(
                OpenSelectionPayload.TYPE,
                OpenSelectionPayload.STREAM_CODEC,
                ClientPayloadHandler::handleOpenSelection);
    }
}