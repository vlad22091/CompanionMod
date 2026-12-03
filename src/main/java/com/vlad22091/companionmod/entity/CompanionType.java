package com.vlad22091.companionmod.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.vlad22091.companionmod.CompanionMod;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

public enum CompanionType {

    CAT("cat", true, ChatFormatting.GOLD,
            ResourceLocation.fromNamespaceAndPath(CompanionMod.MODID, "textures/entity/companion.png")),
    GIRL("girl", true, ChatFormatting.LIGHT_PURPLE,
            ResourceLocation.withDefaultNamespace("textures/entity/player/slim/alex.png")),
    BOY("boy", false, ChatFormatting.AQUA,
            ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png"));

    public static final Codec<CompanionType> CODEC = Codec.STRING.comapFlatMap(
            s -> {
                try {
                    return DataResult.success(CompanionType.valueOf(s.toUpperCase(Locale.ROOT)));
                } catch (IllegalArgumentException e) {
                    return DataResult.error(() -> "Unknown companion type: " + s);
                }
            },
            t -> t.name().toLowerCase(Locale.ROOT));

    private final String id;
    private final boolean slimArms;
    private final ChatFormatting nameColor;
    private final ResourceLocation texture;

    CompanionType(String id, boolean slimArms, ChatFormatting nameColor, ResourceLocation texture) {
        this.id = id;
        this.slimArms = slimArms;
        this.nameColor = nameColor;
        this.texture = texture;
    }

    public String getId() { return id; }
    public boolean hasSlimArms() { return slimArms; }
    public ResourceLocation getTexture() { return texture; }

    /** Ім'я з lang, пофарбоване кольором типу. */
    public MutableComponent getNameComponent() {
        return Component.translatable("companionmod.type." + id + ".name").withStyle(nameColor);
    }

    public static CompanionType byId(String id) {
        for (CompanionType type : values()) {
            if (type.id.equals(id)) return type;
        }
        return CAT;
    }

    public static CompanionType byOrdinal(int ordinal) {
        CompanionType[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : CAT;
    }
}