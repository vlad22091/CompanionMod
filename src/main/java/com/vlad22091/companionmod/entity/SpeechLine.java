package com.vlad22091.companionmod.entity;

/**
 * Каталог усіх реплік компаньйона. Сервер не бачить lang-файлів, тому кількість
 * варіантів кожної репліки описана тут. Ключ у lang:
 * companionmod.speech.<тип>.<базовий ключ>.<номер від 1 до variants>
 */
public enum SpeechLine {
    // Події компаньйона
    MODE_FOLLOW("mode_follow", 3, 40),
    MODE_STAY("mode_stay", 3, 40),

    // Події світу
    RAIN_START("rain_start", 3, 1200),
    NIGHT_FALL("night_fall", 3, 2400),
    DAY_FALL("day_fall", 2, 2400),
    RAIN_STOP("rain_stop", 3, 1200),
    THUNDERSTORM_START("thunderstorm_start", 3, 2400),
    LIGHTNING_NEAR("lightning_near", 3, 200),
    THUNDERSTORM_STOP("thunderstorm_stop", 3, 2400),
    LIGHTNING_HIT("lightning_hit", 3, 100),
    RAIN_SHELTER("rain_shelter", 3, 1200),
    SNOW_START("snow_start", 3, 2400),
    SNOW_STOP("snow_stop", 3, 2400),
    NOON_START("noon_start", 3, 1200),
    EVENING_START("evening_start", 3, 1200),
    MIDNIGHT_START("midnight_start", 3, 1200),
    DAWN_START("dawn_start", 3, 1200),
    FULL_MOON("full_moon", 3, 1200),
    NEW_MOON("new_moon", 3, 1200),

    // Крок 2c: знайомство
    GREETING_FIRST("greeting_first", 3, 1200),
    GREETING_BACK("greeting_back", 3, 1200),
    // Крок 2c: про кота
    WATER_ENTER("water_enter", 3, 600),
    HURT("hurt", 3, 200),
    FALL_DAMAGE("fall_damage", 3, 300),
    ON_FIRE("on_fire", 3, 200),
    DIED("died", 3, 100),
    RESPAWNED("respawned", 3, 100),
    LAVA_NEAR("lava_near", 3, 600),
    FIRE_NEAR("fire_near", 3, 600),
    EXPLOSION_NEAR("explosion_near", 3, 200),
    CAVE_ENTER("cave_enter", 3, 1200),
    CAVE_LEAVE("cave_leave", 3, 1200),
    // Крок 2c: про гравця
    OWNER_DIED("owner_died", 3, 600),
    OWNER_RESPAWNED("owner_respawned", 3, 300),
    OWNER_SLEEP("owner_sleep", 3, 1200),
    OWNER_WAKE("owner_wake", 3, 1200),
    FISH_IN_HAND("fish_in_hand", 3, 1200),
    // Крок 2c: вільні репліки
    IDLE("idle", 5, 6000),

    // Загальні реакції на мобів
    HOSTILE_NEAR("hostile_near", 3, 600),
    ANIMAL_NEAR("animal_near", 3, 2400),
    PREY_NEAR("prey_near", 3, 2400), // риби

    // Ворожі, Оверворлд
    CREEPER_NEAR("creeper_near", 3, 600),
    ZOMBIE_NEAR("zombie_near", 3, 900),
    SKELETON_NEAR("skeleton_near", 3, 900),
    SPIDER_NEAR("spider_near", 3, 900),
    ENDERMAN_NEAR("enderman_near", 3, 600),
    WITCH_NEAR("witch_near", 3, 600),
    SLIME_NEAR("slime_near", 3, 600),
    PHANTOM_NEAR("phantom_near", 3, 600),
    SILVERFISH_NEAR("silverfish_near", 3, 600),
    PILLAGER_NEAR("pillager_near", 3, 900),
    VINDICATOR_NEAR("vindicator_near", 3, 900),
    EVOKER_NEAR("evoker_near", 3, 600),
    ILLUSIONER_NEAR("illusioner_near", 3, 600),
    RAVAGER_NEAR("ravager_near", 3, 600),
    VEX_NEAR("vex_near", 3, 600),
    GUARDIAN_NEAR("guardian_near", 3, 600),
    WARDEN_NEAR("warden_near", 3, 1200),
    BREEZE_NEAR("breeze_near", 3, 600),

    // Незер
    PIGLIN_NEAR("piglin_near", 3, 600),
    ZOMBIFIED_PIGLIN_NEAR("zombified_piglin_near", 3, 600),
    HOGLIN_NEAR("hoglin_near", 3, 600),
    BLAZE_NEAR("blaze_near", 3, 600),
    GHAST_NEAR("ghast_near", 3, 600),
    WITHER_SKELETON_NEAR("wither_skeleton_near", 3, 600),
    STRIDER_NEAR("strider_near", 3, 600),
    MAGMA_CUBE_NEAR("magma_cube_near", 3, 600),

    // Енд і боси
    SHULKER_NEAR("shulker_near", 3, 600),
    ENDER_DRAGON_NEAR("ender_dragon_near", 3, 1200),
    WITHER_NEAR("wither_near", 3, 1200),

    // Мирні тварини
    MOOSHROOM_NEAR("mooshroom_near", 3, 600),
    COW_NEAR("cow_near", 3, 600),
    HORSE_NEAR("horse_near", 3, 600),
    SHEEP_NEAR("sheep_near", 3, 600),
    PIG_NEAR("pig_near", 3, 600),
    CHICKEN_NEAR("chicken_near", 3, 600),
    RABBIT_NEAR("rabbit_near", 3, 600),
    DONKEY_NEAR("donkey_near", 3, 600),
    MULE_NEAR("mule_near", 3, 600),
    SKELETON_HORSE_NEAR("skeleton_horse_near", 3, 600),
    ZOMBIE_HORSE_NEAR("zombie_horse_near", 3, 600),
    LLAMA_NEAR("llama_near", 3, 600),
    CAMEL_NEAR("camel_near", 3, 600),
    SNIFFER_NEAR("sniffer_near", 3, 600),
    GOAT_NEAR("goat_near", 3, 600),
    FOX_NEAR("fox_near", 3, 600),
    OCELOT_NEAR("ocelot_near", 3, 600),
    PARROT_NEAR("parrot_near", 3, 600),
    PANDA_NEAR("panda_near", 3, 600),
    POLAR_BEAR_NEAR("polar_bear_near", 3, 600),
    BEE_NEAR("bee_near", 3, 600),
    TURTLE_NEAR("turtle_near", 3, 600),
    FROG_NEAR("frog_near", 3, 600),
    AXOLOTL_NEAR("axolotl_near", 3, 600),
    ARMADILLO_NEAR("armadillo_near", 3, 600),

    // Нейтральні, інші й мешканці
    WOLF_NEAR("wolf_near", 3, 600),
    BAT_NEAR("bat_near", 3, 1800),
    SQUID_NEAR("squid_near", 3, 1800),
    DOLPHIN_NEAR("dolphin_near", 3, 600),
    ALLAY_NEAR("allay_near", 3, 600),
    VILLAGER_NEAR("villager_near", 3, 1200),
    IRON_GOLEM_NEAR("iron_golem_near", 3, 600),
    SNOW_GOLEM_NEAR("snow_golem_near", 3, 600);

    private final String baseKey;
    private final int variants;
    private final long cooldownTicks;

    SpeechLine(String baseKey, int variants, long cooldownTicks) {
        this.baseKey = baseKey;
        this.variants = variants;
        this.cooldownTicks = cooldownTicks;
    }

    public int getVariants() { return variants; }

    public long getCooldownTicks() { return cooldownTicks; }

    public String key(CompanionType type, int variant) {
        return "companionmod.speech." + type.getId() + "." + baseKey + "." + variant;
    }
}