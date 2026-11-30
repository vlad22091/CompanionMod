package com.vlad22091.companionmod.network;

import com.vlad22091.companionmod.CompanionMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenSelectionPayload() implements CustomPacketPayload {

    public static final OpenSelectionPayload INSTANCE = new OpenSelectionPayload();

    public static final Type<OpenSelectionPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CompanionMod.MODID, "open_selection"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenSelectionPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}