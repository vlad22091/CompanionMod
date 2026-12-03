package com.vlad22091.companionmod;

import com.vlad22091.companionmod.entity.CompanionEntity;
import com.vlad22091.companionmod.entity.SpeechLine;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Події світу, які сутність сама не бачить: ловимо подію NeoForge і шукаємо котів поруч. */
@EventBusSubscriber(modid = CompanionMod.MODID)
public class WorldEvents {

    private static final double LIGHTNING_RADIUS = 48.0;
    /** Ближче цієї відстані (у блоках) блискавка вважається ударом по коту: "near" мовчить. */
    private static final double LIGHTNING_HIT_DISTANCE = 4.0;
    private static final double EXPLOSION_RADIUS = 24.0;

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof LightningBolt bolt)) return;

        AABB area = new AABB(bolt.blockPosition()).inflate(LIGHTNING_RADIUS);
        for (CompanionEntity companion : event.getLevel().getEntitiesOfClass(CompanionEntity.class, area)) {
            if (companion.distanceToSqr(bolt) < LIGHTNING_HIT_DISTANCE * LIGHTNING_HIT_DISTANCE) {
                continue; // реакцію дасть LIGHTNING_HIT
            }
            if (companion.getSenses().isUnderground()) {
                continue; // під землею блискавки не видно
            }
            companion.getSpeech().say(SpeechLine.LIGHTNING_NEAR);
        }
    }

    @SubscribeEvent
    public static void onStruckByLightning(EntityStruckByLightningEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (event.getEntity() instanceof CompanionEntity companion) {
            companion.getSpeech().say(SpeechLine.LIGHTNING_HIT);
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide()) return;

        Vec3 center = event.getExplosion().center();
        AABB area = new AABB(center, center).inflate(EXPLOSION_RADIUS);
        for (CompanionEntity companion : event.getLevel().getEntitiesOfClass(CompanionEntity.class, area)) {
            companion.getSpeech().say(SpeechLine.EXPLOSION_NEAR);
        }
    }
}