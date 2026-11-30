package com.vlad22091.companionmod.client;

import com.vlad22091.companionmod.network.OpenSelectionPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientPayloadHandler {

    public static void handleOpenSelection(OpenSelectionPayload payload, IPayloadContext context) {
        Minecraft.getInstance().setScreen(new CompanionSelectScreen());
    }
}