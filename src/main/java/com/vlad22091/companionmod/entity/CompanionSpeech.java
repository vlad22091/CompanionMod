package com.vlad22091.companionmod.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/**
 * Мова одного компаньйона. Два канали, обидва лише для власника:
 * say()    - репліка в чат у форматі <Ім'я> текст (з кулдаунами);
 * notify() - подія над панеллю предметів (action bar).
 * Стан кулдаунів живе в цьому об'єкті (не static) і не зберігається в NBT.
 */
public class CompanionSpeech {

    /** Мінімальний проміжок між будь-якими двома репліками. */
    private static final long GLOBAL_GAP_TICKS = 60L;

    /** Типи, для яких вже написано репліки. Дівчину й хлопця додамо пізніше. */
    private static final Set<CompanionType> SPEAKING_TYPES = EnumSet.of(CompanionType.CAT);

    private final CompanionEntity companion;
    private final EnumMap<SpeechLine, Long> lastSaid = new EnumMap<>(SpeechLine.class);
    private long lastAnyTick = -GLOBAL_GAP_TICKS;

    public CompanionSpeech(CompanionEntity companion) {
        this.companion = companion;
    }

    /** Репліка в чат. true, якщо її справді показано. */
    public boolean say(SpeechLine line) {
        CompanionType type = companion.getCompanionType();
        if (!SPEAKING_TYPES.contains(type)) return false;

        ServerPlayer owner = findOwner();
        if (owner == null) return false;

        long now = companion.level().getGameTime();
        if (now - lastAnyTick < GLOBAL_GAP_TICKS) return false;
        Long last = lastSaid.get(line);
        if (last != null && now - last < line.getCooldownTicks()) return false;

        int variant = companion.getRandom().nextInt(line.getVariants()) + 1;
        Component text = Component.translatable(line.key(type, variant));
        // chat.type.text - ванільний формат "<%s> %s"
        owner.sendSystemMessage(Component.translatable("chat.type.text", type.getNameComponent(), text));

        lastAnyTick = now;
        lastSaid.put(line, now);
        return true;
    }

    /** Подія над панеллю предметів. Ключ отримує ім'я компаньйона як %s. */
    public void notify(String key) {
        ServerPlayer owner = findOwner();
        if (owner == null) return;
        owner.displayClientMessage(
                Component.translatable(key, companion.getCompanionType().getNameComponent()), true);
    }

    @Nullable
    private ServerPlayer findOwner() {
        if (!(companion.level() instanceof ServerLevel level)) return null;
        UUID ownerId = companion.getOwnerUUID();
        if (ownerId == null) return null;
        return level.getServer().getPlayerList().getPlayer(ownerId);
    }
}