package com.bokmcdok.butterflies.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ButterfliesConfig {
    public static final ForgeConfigSpec COMMON_CONFIG;
    public static final ForgeConfigSpec SERVER_CONFIG;

    // Group common config values in a static inner class
    public static class Common {
        public static ForgeConfigSpec.Builder commonBuilder =
                new ForgeConfigSpec.Builder()
                        .comment("Common configs for the butterflies mod.")
                        .push("butterfly_options");

        public static ForgeConfigSpec.DoubleValue doubleEggChance =
                commonBuilder
                        .comment("Chance a butterfly has double eggs.")
                        .defineInRange("double_egg_chance", 0.0625, 0, 1);

        public static ForgeConfigSpec.IntValue eggLimit =
                commonBuilder.comment("Eggs per butterfly.").defineInRange("egg_limit", 1, 0, 1024);

        public static ForgeConfigSpec.IntValue maxDensity =
                commonBuilder
                        .comment(
                                "Butterfly max density in a 32x32x32 area before breeding is disabled (0 ignores).")
                        .defineInRange("max_density", 16, 0, 1024);

        public static ForgeConfigSpec.BooleanValue enableLifespan =
                commonBuilder
                        .comment("If true, butterflies will die naturally.")
                        .define("enable_lifespan", true);

        public static ForgeConfigSpec.BooleanValue enablePollination =
                commonBuilder
                        .comment("If true, butterflies will pollinate flowers.")
                        .define("enable_pollination", true);

        public static ForgeConfigSpec.BooleanValue enableHostileButterflies =
                commonBuilder
                        .comment("If true, hostile butterflies will spawn.")
                        .define("enable_hostile_butterflies", true);

        public static ForgeConfigSpec.IntValue villagerPossessionChance =
                commonBuilder
                        .comment(
                                "Chance out of 1000 that Villagers are spawned with Peacemaker Butterflies. "
                                        + "Requires hostile butterflies enabled.")
                        .defineInRange("villager_possession_chance", 17, 0, 1000);

        public static ForgeConfigSpec.IntValue wanderingTraderPossessionChance =
                commonBuilder
                        .comment(
                                "Chance out of 1000 that Wandering Traders are spawned with Peacemaker Butterflies. "
                                        + "Requires hostile butterflies enabled.")
                        .defineInRange("wandering_trader_possession_chance", 35, 0, 1000);

        public static ForgeConfigSpec.IntValue illagerPossessionChance =
                commonBuilder
                        .comment(
                                "Chance out of 1000 that Illagers are spawned with Peacemaker Butterflies. "
                                        + "Requires hostile butterflies enabled.")
                        .defineInRange("illager_possession_chance", 50, 0, 1000);

        public static ForgeConfigSpec.IntValue butterflyGolemSpawnChance =
                commonBuilder
                        .comment(
                                "Chance out of 1000 that a Butterfly Golem will spawn instead of an Iron Golem.")
                        .defineInRange("butterfly_golem_spawn_chance", 4, 0, 1000);
    }

    // Group server config values in a static inner class
    public static class Server {
        public static ForgeConfigSpec.Builder serverBuilder =
                new ForgeConfigSpec.Builder()
                        .comment("Server configs for the butterflies mod.")
                        .push("butterfly_options");
        public static ForgeConfigSpec.BooleanValue debugInformation =
                serverBuilder.comment("If true, render debug info.").define("debug_info", false);
        ;
    }

    static {
        COMMON_CONFIG = Common.commonBuilder.build();
        Server.serverBuilder.pop();
        SERVER_CONFIG = Server.serverBuilder.build();
    }
}
