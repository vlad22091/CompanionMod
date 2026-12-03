package com.vlad22091.companionmod;

import com.vlad22091.companionmod.data.ModAttachments;
import com.vlad22091.companionmod.entity.CompanionEntity;
import com.vlad22091.companionmod.entity.CompanionLookup;
import com.vlad22091.companionmod.entity.SpeechLine;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Події про власника: вхід у світ, смерть, відродження, привітання. */
@EventBusSubscriber(modid = CompanionMod.MODID)
public class OwnerEvents {

    /** Скільки тіків після входу привітання ще актуальне (30 секунд). */
    private static final long GREETING_WINDOW_TICKS = 600L;

    /** Власник -> ігровий час, до якого привітання при вході дійсне. */
    private static final Map<UUID, Long> PENDING_GREETING = new ConcurrentHashMap<>();
    /** Власники, яким компаньйон має сказати перше знайомство. */
    private static final Set<UUID> PENDING_FIRST_GREETING = ConcurrentHashMap.newKeySet();

    /** Викликається компаньйоном: true один раз після входу власника (і лише в межах вікна). */
    public static boolean consumeGreeting(@Nullable UUID owner, long now) {
        if (owner == null) return false;
        Long expiry = PENDING_GREETING.remove(owner);
        return expiry != null && now <= expiry;
    }

    /** Ставить у чергу перше знайомство (його скаже компаньйон за секунду після появи). */
    public static void queueFirstGreeting(UUID owner) {
        PENDING_FIRST_GREETING.add(owner);
    }

    public static boolean consumeFirstGreeting(@Nullable UUID owner) {
        return owner != null && PENDING_FIRST_GREETING.remove(owner);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // Лише якщо компаньйон уже є: для першого входу є GREETING_FIRST
        if (player.getData(ModAttachments.COMPANION_DATA).hasCompanion()) {
            PENDING_GREETING.put(player.getUUID(), player.level().getGameTime() + GREETING_WINDOW_TICKS);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PENDING_GREETING.remove(event.getEntity().getUUID());
        PENDING_FIRST_GREETING.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CompanionEntity companion = CompanionLookup.find(player);
        if (companion != null) companion.getSpeech().say(SpeechLine.OWNER_DIED);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.isEndConquered()) return; // повернення з Краю, а не смерть
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CompanionEntity companion = CompanionLookup.find(player);
        if (companion != null) companion.getSpeech().say(SpeechLine.OWNER_RESPAWNED);
    }
}