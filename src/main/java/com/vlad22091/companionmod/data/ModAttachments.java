package com.vlad22091.companionmod.data;

import com.vlad22091.companionmod.CompanionMod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import java.util.function.Supplier;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CompanionMod.MODID);

    public static final Supplier<AttachmentType<CompanionData>> COMPANION_DATA =
            ATTACHMENT_TYPES.register("companion_data", () ->
                    AttachmentType.builder(() -> CompanionData.EMPTY)
                            .serialize(CompanionData.CODEC.codec())
                            .copyOnDeath()
                            .build());
}