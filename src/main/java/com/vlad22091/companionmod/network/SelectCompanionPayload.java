package com.vlad22091.companionmod.network;

import com.vlad22091.companionmod.CompanionMod;
import com.vlad22091.companionmod.entity.CompanionSpawner;
import com.vlad22091.companionmod.entity.CompanionType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SelectCompanionPayload(CompanionType companionType) implements CustomPacketPayload {

    public static final Type<SelectCompanionPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CompanionMod.MODID, "select_companion"));

    public static final StreamCodec<ByteBuf, SelectCompanionPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(
                    i -> new SelectCompanionPayload(CompanionType.values()[i]),
                    payload -> payload.companionType().ordinal()
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // Виконується на сервері
    public static void handle(SelectCompanionPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            CompanionSpawner.spawnFor(player, payload.companionType());
        }
    }
}