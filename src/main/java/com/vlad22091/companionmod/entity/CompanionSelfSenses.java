package com.vlad22091.companionmod.entity;

import com.vlad22091.companionmod.OwnerEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Відчуття компаньйона про самого себе й власника: вода, вогонь, лава, печера,
 * сон і риба в руці власника, привітання, вільні репліки. Раз на секунду.
 * Реагуємо на ПЕРЕХІД стану; перший запуск лише запам'ятовує стан.
 */
public class CompanionSelfSenses {

    private static final int HAZARD_RADIUS = 3;
    private static final double FISH_DISTANCE_SQR = 8.0 * 8.0;
    private static final double IDLE_OWNER_DISTANCE_SQR = 32.0 * 32.0;
    /** Вільна репліка: не раніше ніж через 5 хвилин і не пізніше ніж через 10. */
    private static final long IDLE_MIN_TICKS = 6000L;
    private static final int IDLE_EXTRA_TICKS = 6000;

    private final CompanionEntity companion;

    private boolean initialized = false;
    private boolean wasInWater, wasOnFire, wasLavaNear, wasFireNear;
    private boolean wasUnderground, wasFishInHand, wasOwnerSleeping;
    private long nextIdleTick = -1;

    public CompanionSelfSenses(CompanionEntity companion) {
        this.companion = companion;
    }

    public void tick() {
        Level level = companion.level();
        long now = level.getGameTime();

        // Привітання після входу у світ
        if (OwnerEvents.consumeGreeting(companion.getOwnerUUID(), now)) {
            companion.getSpeech().say(SpeechLine.GREETING_BACK);
        }
        if (OwnerEvents.consumeFirstGreeting(companion.getOwnerUUID())) {
            companion.getSpeech().say(SpeechLine.GREETING_FIRST);
        }
        BlockPos pos = companion.blockPosition();
        ServerPlayer owner = findOwnerPlayer();

        boolean inWater = companion.isInWater();
        boolean onFire = companion.isOnFire();
        boolean lavaNear = isBlockNear(pos, p -> level.getFluidState(p).is(FluidTags.LAVA));
        boolean fireNear = isBlockNear(pos, p -> level.getBlockState(p).is(BlockTags.FIRE));
        boolean underground = companion.getSenses().isUnderground();
        boolean ownerSleeping = owner != null && owner.isSleeping();
        boolean ownerNearby = owner != null && owner.level() == level;
        boolean fishInHand = ownerNearby
                && companion.distanceToSqr(owner) <= FISH_DISTANCE_SQR
                && (owner.getMainHandItem().is(ItemTags.FISHES)
                || owner.getOffhandItem().is(ItemTags.FISHES));

        // Порядок = пріоритет: спершу небезпека, потім власник, потім довкілля
        SpeechLine toSay = null;
        if (initialized) {
            if (onFire && !wasOnFire) toSay = SpeechLine.ON_FIRE;
            else if (lavaNear && !wasLavaNear) toSay = SpeechLine.LAVA_NEAR;
            else if (fireNear && !wasFireNear) toSay = SpeechLine.FIRE_NEAR;
            else if (inWater && !wasInWater) toSay = SpeechLine.WATER_ENTER;
            else if (ownerSleeping && !wasOwnerSleeping) toSay = SpeechLine.OWNER_SLEEP;
            else if (!ownerSleeping && wasOwnerSleeping) toSay = SpeechLine.OWNER_WAKE;
            else if (fishInHand && !wasFishInHand) toSay = SpeechLine.FISH_IN_HAND;
            else if (underground && !wasUnderground) toSay = SpeechLine.CAVE_ENTER;
            else if (!underground && wasUnderground) toSay = SpeechLine.CAVE_LEAVE;
        }

        if (toSay != null) {
            companion.getSpeech().say(toSay);
        } else {
            tickIdle(now, ownerNearby ? owner : null);
        }

        wasInWater = inWater;
        wasOnFire = onFire;
        wasLavaNear = lavaNear;
        wasFireNear = fireNear;
        wasUnderground = underground;
        wasFishInHand = fishInHand;
        wasOwnerSleeping = ownerSleeping;
        initialized = true;
    }

    /** Вільна репліка: раз на кілька хвилин, коли кіт стоїть і власник поруч. */
    private void tickIdle(long now, @Nullable ServerPlayer nearbyOwner) {
        if (nextIdleTick < 0) {
            nextIdleTick = now + IDLE_MIN_TICKS + companion.getRandom().nextInt(IDLE_EXTRA_TICKS);
            return;
        }
        if (now < nextIdleTick) return;
        if (nearbyOwner == null || !companion.getNavigation().isDone()
                || companion.distanceToSqr(nearbyOwner) > IDLE_OWNER_DISTANCE_SQR) {
            return; // умови не виконані: перевіримо ще раз за секунду
        }

        boolean said = companion.getSpeech().say(SpeechLine.IDLE);
        nextIdleTick = now + (said
                ? IDLE_MIN_TICKS + companion.getRandom().nextInt(IDLE_EXTRA_TICKS)
                : 600L);
    }

    /** Чи є поруч блок за умовою (куб 7x4x7 навколо ніг компаньйона). */
    private static boolean isBlockNear(BlockPos center, Predicate<BlockPos> test) {
        for (BlockPos p : BlockPos.betweenClosed(
                center.offset(-HAZARD_RADIUS, -2, -HAZARD_RADIUS),
                center.offset(HAZARD_RADIUS, 1, HAZARD_RADIUS))) {
            if (test.test(p)) return true;
        }
        return false;
    }

    @Nullable
    private ServerPlayer findOwnerPlayer() {
        UUID ownerId = companion.getOwnerUUID();
        if (ownerId == null || !(companion.level() instanceof ServerLevel level)) return null;
        return level.getServer().getPlayerList().getPlayer(ownerId);
    }
}