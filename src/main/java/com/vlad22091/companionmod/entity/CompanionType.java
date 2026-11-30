package com.vlad22091.companionmod.entity;

import com.vlad22091.companionmod.CompanionMod;

import net.minecraft.resources.ResourceLocation;

public enum CompanionType {

    CAT("cat", true,
            ResourceLocation.fromNamespaceAndPath(CompanionMod.MODID, "textures/entity/companion.png")),
    GIRL("girl", true,
            ResourceLocation.withDefaultNamespace("textures/entity/player/slim/alex.png")),
    BOY("boy", false,
            ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png"));

    private final String id;
    private final boolean slimArms;
    private final ResourceLocation texture;

    CompanionType(String id, boolean slimArms, ResourceLocation texture) {
        this.id = id;
        this.slimArms = slimArms;
        this.texture = texture;
    }

    public String getId() { return id; }
    public boolean hasSlimArms() { return slimArms; }
    public ResourceLocation getTexture() { return texture; }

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
