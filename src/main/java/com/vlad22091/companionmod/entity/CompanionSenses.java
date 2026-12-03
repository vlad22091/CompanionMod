package com.vlad22091.companionmod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * "Органи чуття" компаньйона: що він помічає навколо. Викликається раз на секунду.
 * Принцип: реагуємо на ПЕРЕХІД стану (не було -> з'явилось), а не на сам стан.
 */
public class CompanionSenses {

    /** Правило реакції на моба: яка репліка, в якому радіусі, яких мобів стосується. */
    private record MobRule(SpeechLine line, double radius, Predicate<Mob> matches) {}

    /** Допоміжний предикат: моб одного з перелічених типів. */
    private static Predicate<Mob> isType(EntityType<?>... types) {
        return mob -> {
                for (EntityType<?> t : types) {
                if (mob.getType() == t) return true;
            }
            return false;
        };
    }

    /**
     * ПРАВИЛА РЕАКЦІЙ НА МОБІВ. Порядок = пріоритет: якщо в одну секунду з'явилось кілька
     * мобів, кіт скаже репліку першого правила зі списку. Тому конкретні правила ставимо
     * ВИЩЕ за загальні. Кожне правило має власний SpeechLine (не повторюйте).
     */
    private static final List<MobRule> MOB_RULES = List.of(
            // ===== КОНКРЕТНІ (мають бути вище за загальні) =====

            // --- Боси (великий радіус) ---
            new MobRule(SpeechLine.ENDER_DRAGON_NEAR, 32, isType(EntityType.ENDER_DRAGON)),
            new MobRule(SpeechLine.WITHER_NEAR, 32, isType(EntityType.WITHER)),
            new MobRule(SpeechLine.WARDEN_NEAR, 24, isType(EntityType.WARDEN)),

            // --- Ворожі, Оверворлд ---
            new MobRule(SpeechLine.CREEPER_NEAR, 16, isType(EntityType.CREEPER)),
            new MobRule(SpeechLine.ZOMBIE_NEAR, 16,
                    isType(EntityType.ZOMBIE, EntityType.HUSK, EntityType.DROWNED, EntityType.ZOMBIE_VILLAGER)),
            new MobRule(SpeechLine.SKELETON_NEAR, 16,
                    isType(EntityType.SKELETON, EntityType.STRAY, EntityType.BOGGED)),
            new MobRule(SpeechLine.SPIDER_NEAR, 16, isType(EntityType.SPIDER, EntityType.CAVE_SPIDER)),
            new MobRule(SpeechLine.ENDERMAN_NEAR, 16, isType(EntityType.ENDERMAN)),
            new MobRule(SpeechLine.WITCH_NEAR, 16, isType(EntityType.WITCH)),
            new MobRule(SpeechLine.SLIME_NEAR, 16, isType(EntityType.SLIME)),
            new MobRule(SpeechLine.MAGMA_CUBE_NEAR, 16, isType(EntityType.MAGMA_CUBE)),
            new MobRule(SpeechLine.PHANTOM_NEAR, 16, isType(EntityType.PHANTOM)),
            new MobRule(SpeechLine.SILVERFISH_NEAR, 12, isType(EntityType.SILVERFISH, EntityType.ENDERMITE)),
            new MobRule(SpeechLine.RAVAGER_NEAR, 16, isType(EntityType.RAVAGER)),
            new MobRule(SpeechLine.PILLAGER_NEAR, 16, isType(EntityType.PILLAGER)),
            new MobRule(SpeechLine.VINDICATOR_NEAR, 16, isType(EntityType.VINDICATOR)),
            new MobRule(SpeechLine.EVOKER_NEAR, 16, isType(EntityType.EVOKER)),
            new MobRule(SpeechLine.ILLUSIONER_NEAR, 16, isType(EntityType.ILLUSIONER)),
            new MobRule(SpeechLine.VEX_NEAR, 16, isType(EntityType.VEX)),
            new MobRule(SpeechLine.GUARDIAN_NEAR, 16,
                    isType(EntityType.GUARDIAN, EntityType.ELDER_GUARDIAN)),
            new MobRule(SpeechLine.BREEZE_NEAR, 16, isType(EntityType.BREEZE)),

            // --- Незер ---
            new MobRule(SpeechLine.PIGLIN_NEAR, 16, isType(EntityType.PIGLIN, EntityType.PIGLIN_BRUTE)),
            new MobRule(SpeechLine.ZOMBIFIED_PIGLIN_NEAR, 16, isType(EntityType.ZOMBIFIED_PIGLIN)),
            new MobRule(SpeechLine.HOGLIN_NEAR, 16, isType(EntityType.HOGLIN, EntityType.ZOGLIN)),
            new MobRule(SpeechLine.BLAZE_NEAR, 16, isType(EntityType.BLAZE)),
            new MobRule(SpeechLine.GHAST_NEAR, 24, isType(EntityType.GHAST)),
            new MobRule(SpeechLine.WITHER_SKELETON_NEAR, 16, isType(EntityType.WITHER_SKELETON)),
            new MobRule(SpeechLine.STRIDER_NEAR, 14, isType(EntityType.STRIDER)),

            // --- Енд ---
            new MobRule(SpeechLine.SHULKER_NEAR, 16, isType(EntityType.SHULKER)),

            // --- Мирні тварини ---
            new MobRule(SpeechLine.MOOSHROOM_NEAR, 14, isType(EntityType.MOOSHROOM)),
            new MobRule(SpeechLine.COW_NEAR, 14, isType(EntityType.COW)),
            new MobRule(SpeechLine.HORSE_NEAR, 14, isType(EntityType.HORSE)),
            new MobRule(SpeechLine.PIG_NEAR, 14, isType(EntityType.PIG)),
            new MobRule(SpeechLine.SHEEP_NEAR, 14, isType(EntityType.SHEEP)),
            new MobRule(SpeechLine.CHICKEN_NEAR, 14, isType(EntityType.CHICKEN)),
            new MobRule(SpeechLine.RABBIT_NEAR, 14, isType(EntityType.RABBIT)),
            new MobRule(SpeechLine.DONKEY_NEAR, 14, isType(EntityType.DONKEY)),
            new MobRule(SpeechLine.MULE_NEAR, 14, isType(EntityType.MULE)),
            new MobRule(SpeechLine.SKELETON_HORSE_NEAR, 14, isType(EntityType.SKELETON_HORSE)),
            new MobRule(SpeechLine.ZOMBIE_HORSE_NEAR, 14, isType(EntityType.ZOMBIE_HORSE)),
            new MobRule(SpeechLine.LLAMA_NEAR, 14, isType(EntityType.LLAMA, EntityType.TRADER_LLAMA)),
            new MobRule(SpeechLine.CAMEL_NEAR, 14, isType(EntityType.CAMEL)),
            new MobRule(SpeechLine.SNIFFER_NEAR, 14, isType(EntityType.SNIFFER)),
            new MobRule(SpeechLine.GOAT_NEAR, 14, isType(EntityType.GOAT)),
            new MobRule(SpeechLine.FOX_NEAR, 14, isType(EntityType.FOX)),
            new MobRule(SpeechLine.OCELOT_NEAR, 14, isType(EntityType.OCELOT)),
            new MobRule(SpeechLine.PARROT_NEAR, 14, isType(EntityType.PARROT)),
            new MobRule(SpeechLine.PANDA_NEAR, 14, isType(EntityType.PANDA)),
            new MobRule(SpeechLine.POLAR_BEAR_NEAR, 14, isType(EntityType.POLAR_BEAR)),
            new MobRule(SpeechLine.BEE_NEAR, 10, isType(EntityType.BEE)),
            new MobRule(SpeechLine.TURTLE_NEAR, 14, isType(EntityType.TURTLE)),
            new MobRule(SpeechLine.FROG_NEAR, 12, isType(EntityType.FROG, EntityType.TADPOLE)),
            new MobRule(SpeechLine.AXOLOTL_NEAR, 12, isType(EntityType.AXOLOTL)),
            new MobRule(SpeechLine.ARMADILLO_NEAR, 14, isType(EntityType.ARMADILLO)),

            // --- Нейтральні, інші й мешканці ---
            new MobRule(SpeechLine.WOLF_NEAR, 14, isType(EntityType.WOLF)),
            new MobRule(SpeechLine.BAT_NEAR, 10, isType(EntityType.BAT)),
            new MobRule(SpeechLine.SQUID_NEAR, 12, isType(EntityType.SQUID, EntityType.GLOW_SQUID)),
            new MobRule(SpeechLine.DOLPHIN_NEAR, 14, isType(EntityType.DOLPHIN)),
            new MobRule(SpeechLine.ALLAY_NEAR, 14, isType(EntityType.ALLAY)),
            new MobRule(SpeechLine.VILLAGER_NEAR, 14,
                    isType(EntityType.VILLAGER, EntityType.WANDERING_TRADER)),
            new MobRule(SpeechLine.IRON_GOLEM_NEAR, 14, isType(EntityType.IRON_GOLEM)),
            new MobRule(SpeechLine.SNOW_GOLEM_NEAR, 14, isType(EntityType.SNOW_GOLEM)),

            // ===== ЗАГАЛЬНІ (запасні для всіх, кого не покрито вище) =====
            new MobRule(SpeechLine.HOSTILE_NEAR, 16, mob -> mob instanceof Enemy),
            // PREY_NEAR тепер для риб
            new MobRule(SpeechLine.PREY_NEAR, 12,
                    isType(EntityType.COD, EntityType.SALMON, EntityType.TROPICAL_FISH, EntityType.PUFFERFISH)),
            new MobRule(SpeechLine.ANIMAL_NEAR, 12, mob -> mob instanceof Animal && !(mob instanceof Cat))
    );

    /** Радіус пошуку = найбільший радіус серед правил (шукаємо один раз для всіх). */
    private static final double SEARCH_RADIUS =
            MOB_RULES.stream().mapToDouble(MobRule::radius).max().orElse(0);


    /** Скільки блоків нижче поверхні вважається "під землею". */
    private static final int UNDERGROUND_DEPTH = 8;
    /** Максимальне світло неба, при якому ще вважається "під землею". */
    private static final int UNDERGROUND_MAX_SKYLIGHT = 4;


    private final CompanionEntity companion;

    @Nullable private Boolean wasRaining = null;
    @Nullable private Boolean wasThundering = null;
    @Nullable private Boolean wasSnowingHere = null;
    @Nullable private Boolean wasExposedToRain = null;

    private enum DayPhase {
        MORNING, NOON, EVENING, NIGHT, MIDNIGHT, DAWN;

        static DayPhase at(long dayTime) {
            long t = dayTime % 24000L;
            if (t < 6000L) return MORNING;
            if (t < 12000L) return NOON;
            if (t < 13000L) return EVENING;
            if (t < 18000L) return NIGHT;
            if (t < 23000L) return MIDNIGHT;
            return DAWN;
        }
    }

    @Nullable private DayPhase lastPhase = null;
    private final Set<SpeechLine> activeRules = EnumSet.noneOf(SpeechLine.class);

    public CompanionSenses(CompanionEntity companion) {
        this.companion = companion;
    }

    public void tick() {
        if (!isUnderground()) {
            checkWeather();
            checkTime();
        }
        checkMobs();
    }
    public boolean isUnderground() {
        Level level = companion.level();
        BlockPos pos = companion.blockPosition();
        int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        boolean deep = surface - pos.getY() >= UNDERGROUND_DEPTH;
        return deep && level.getBrightness(LightLayer.SKY, pos) <= UNDERGROUND_MAX_SKYLIGHT;
    }

    private void resetWeather() {
        wasRaining = null;
        wasThundering = null;
        wasSnowingHere = null;
        wasExposedToRain = null;
    }

    private void checkWeather() {
        Level level = companion.level();
        // У вимірах без неба (Незер, Край) погоди нема: скидаємо стан
        if (!level.dimensionType().hasSkyLight()) {
            resetWeather();
            return;
        }

        BlockPos pos = companion.blockPosition();
        boolean raining = level.isRaining(); // у світі йде опад (дощ чи сніг, залежно від біому)
        boolean thundering = level.isThundering();
        boolean skyVisible = level.canSeeSky(pos);
        Biome.Precipitation precip = level.getBiome(pos).value().getPrecipitationAt(pos);

        boolean snowingHere = raining && precip == Biome.Precipitation.SNOW;
        boolean exposedToRain = level.isRainingAt(pos); // дощ саме на коті
        boolean roofOverRain = raining && precip == Biome.Precipitation.RAIN && !skyVisible;

        // Порядок = пріоритет: якщо в одну секунду збіглось кілька подій,
        // скаже першу (решту відсікає глобальний проміжок між репліками).
        if (wasThundering != null && !wasThundering && thundering) {
            companion.getSpeech().say(SpeechLine.THUNDERSTORM_START);
        }
        if (wasThundering != null && wasThundering && !thundering) {
            companion.getSpeech().say(SpeechLine.THUNDERSTORM_STOP);
        }
        if (wasSnowingHere != null && !wasSnowingHere && snowingHere && skyVisible) {
            companion.getSpeech().say(SpeechLine.SNOW_START);
        }
        if (wasRaining != null && wasRaining && !raining) {
            // Опад скінчився: сніг чи дощ? Залежить від того, що було перед цим
            if (wasSnowingHere != null && wasSnowingHere) {
                companion.getSpeech().say(SpeechLine.SNOW_STOP);
            } else {
                companion.getSpeech().say(SpeechLine.RAIN_STOP);
            }
        }
        if (wasExposedToRain != null && wasExposedToRain && roofOverRain) {
            companion.getSpeech().say(SpeechLine.RAIN_SHELTER);
        }

        wasRaining = raining;
        wasThundering = thundering;
        wasSnowingHere = snowingHere;
        wasExposedToRain = exposedToRain;
    }
    private void checkTime() {
        Level level = companion.level();
        // Виміри з фіксованим часом (Незер, Край) доби не мають
        if (level.dimensionType().hasFixedTime()) {
            lastPhase = null;
            return;
        }

        DayPhase phase = DayPhase.at(level.getDayTime());
        // Перший запуск лише запам'ятовує фазу, щоб кіт не говорив одразу при завантаженні
        if (lastPhase != null && phase != lastPhase) {
            switch (phase) {
                case MORNING -> companion.getSpeech().say(SpeechLine.DAY_FALL);
                case NOON -> companion.getSpeech().say(SpeechLine.NOON_START);
                case EVENING -> companion.getSpeech().say(SpeechLine.EVENING_START);
                case NIGHT -> {
                    int moon = level.getMoonPhase(); // 0 = повний місяць, 4 = новий
                    if (moon == 0) {
                        companion.getSpeech().say(SpeechLine.FULL_MOON);
                    } else if (moon == 4) {
                        companion.getSpeech().say(SpeechLine.NEW_MOON);
                    } else {
                        companion.getSpeech().say(SpeechLine.NIGHT_FALL);
                    }
                }
                case MIDNIGHT -> companion.getSpeech().say(SpeechLine.MIDNIGHT_START);
                case DAWN -> companion.getSpeech().say(SpeechLine.DAWN_START);
            }
        }
        lastPhase = phase;
    }

    private void checkMobs() {
        Level level = companion.level();
        AABB box = companion.getBoundingBox().inflate(SEARCH_RADIUS);

        // Усі живі моби в зоні, яких кіт бачить (себе й інших компаньйонів не рахуємо)
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class, box,
                m -> m != companion && !(m instanceof CompanionEntity)
                        && m.isAlive() && companion.hasLineOfSight(m));

        SpeechLine toSay = null;
        for (MobRule rule : MOB_RULES) {
            double r2 = rule.radius() * rule.radius();
            boolean matched = false;
            for (Mob m : mobs) {
                if (companion.distanceToSqr(m) <= r2 && rule.matches().test(m)) {
                    matched = true;
                    break;
                }
            }

            boolean wasActive = activeRules.contains(rule.line());
            if (matched) {
                activeRules.add(rule.line());
                if (!wasActive && toSay == null) {
                    toSay = rule.line(); // перше за пріоритетом нове правило
                }
            } else {
                activeRules.remove(rule.line());
            }
        }

        if (toSay != null) {
            companion.getSpeech().say(toSay);
        }
    }
}