package dev.hearthworks;

import net.neoforged.neoforge.common.ModConfigSpec;
import toughasnails.api.temperature.TemperatureLevel;

/**
 * Common config, written to {@code config/hearthworks-common.toml}.
 */
public final class HearthConfig {

    /** When the "outdoor winter" rule applies. */
    public enum WinterMode {
        /** Only while it is raining/snowing and the biome is cold enough for snow (vanilla check). */
        SNOWING,
        /** Always, in every natural dimension (the Overworld). Use this together with an eternal-snow mod. */
        ALWAYS
    }

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // ---------------------------------------------------------------- winter

    public static final ModConfigSpec.BooleanValue WINTER_ENABLED;
    public static final ModConfigSpec.EnumValue<WinterMode> WINTER_MODE;
    public static final ModConfigSpec.EnumValue<TemperatureLevel> WINTER_OUTDOOR_LEVEL;

    // ---------------------------------------------------------------- create heat

    public static final ModConfigSpec.BooleanValue CREATE_HEAT_ENABLED;
    public static final ModConfigSpec.IntValue LIT_HEAT_THRESHOLD;
    public static final ModConfigSpec.IntValue LIT_HEAT_BONUS;
    public static final ModConfigSpec.IntValue STRONG_HEAT_THRESHOLD;
    public static final ModConfigSpec.IntValue STRONG_HEAT_BONUS;

    // ---------------------------------------------------------------- machine frost

    public static final ModConfigSpec.BooleanValue FREEZE_ENABLED;
    public static final ModConfigSpec.BooleanValue FREEZE_REQUIRE_COLD_BIOME;
    public static final ModConfigSpec.IntValue FREEZE_SECONDS_TO_FREEZE;
    public static final ModConfigSpec.IntValue FREEZE_SECONDS_TO_MELT;
    public static final ModConfigSpec.IntValue FREEZE_SECONDS_TO_THAW;
    public static final ModConfigSpec.DoubleValue FREEZE_DRAG_AT_FULL_FROST;
    public static final ModConfigSpec.DoubleValue FREEZE_WARNING_THRESHOLD;
    public static final ModConfigSpec.IntValue FREEZE_HEAT_RADIUS;
    public static final ModConfigSpec.IntValue FREEZE_HEAT_THRESHOLD;
    public static final ModConfigSpec.IntValue FREEZE_WARD_RADIUS;
    public static final ModConfigSpec.BooleanValue FREEZE_PARTICLES;
    public static final ModConfigSpec.BooleanValue FREEZE_OVERLAY;
    public static final ModConfigSpec.IntValue FREEZE_OVERLAY_RANGE;

    static {
        BUILDER.push("winter");
        WINTER_ENABLED = BUILDER
                .comment("Cap the temperature of positions that are open to the sky while it is winter.",
                        "This does not depend on how the snow is produced, so it works with any eternal-snow mod.")
                .define("enabled", true);
        WINTER_MODE = BUILDER
                .comment("SNOWING: only while it is precipitating in a biome cold enough for snow.",
                        "ALWAYS: permanently, in every natural dimension (use with an eternal-snow mod).")
                .defineEnum("mode", WinterMode.SNOWING);
        WINTER_OUTDOOR_LEVEL = BUILDER
                .comment("The warmest temperature level an exposed player can reach during winter.",
                        "ICY is the dangerous level in Tough As Nails (freezing damage). COLD is a gentler winter.",
                        "Covered positions follow the normal Tough As Nails rules.")
                .defineEnum("outdoor_level", TemperatureLevel.ICY);
        BUILDER.pop();

        BUILDER.push("create_heat");
        CREATE_HEAT_ENABLED = BUILDER
                .comment("Let Create heat sources warm players through Tough As Nails.",
                        "Reads Create's BoilerHeater registry, so addon blocks that register a heater also work.",
                        "Blocks that Tough As Nails already treats as heating (campfire, lava...) are not counted twice.")
                .define("enabled", true);
        LIT_HEAT_THRESHOLD = BUILDER
                .comment("Minimum Create heat value for the normal bonus.",
                        "Create heat: 0 = passive (smouldering, no fuel), 1 = fuelled Blaze Burner, 2 = superheated Blaze Burner.")
                .defineInRange("lit_heat_threshold", 1, 0, 10);
        LIT_HEAT_BONUS = BUILDER
                .comment("Temperature levels gained near a source that reaches lit_heat_threshold.")
                .defineInRange("lit_heat_bonus", 1, 0, 4);
        STRONG_HEAT_THRESHOLD = BUILDER
                .comment("Minimum Create heat value for the strong bonus (a superheated Blaze Burner by default).")
                .defineInRange("strong_heat_threshold", 2, 0, 10);
        STRONG_HEAT_BONUS = BUILDER
                .comment("Temperature levels gained near a source that reaches strong_heat_threshold.",
                        "Tough As Nails' own thermoregulator gives 2 levels, so 2 matches that.")
                .defineInRange("strong_heat_bonus", 2, 0, 4);
        BUILDER.pop();

        BUILDER.push("freeze");
        FREEZE_ENABLED = BUILDER
                .comment("Create machines that are open to the sky during winter slowly build up frost.",
                        "Frost on a stress SOURCE (water wheel, windmill, steam engine, motor...) removes its stress capacity,",
                        "so at 100% it is frozen solid and gives nothing.",
                        "Frost on a stress CONSUMER (press, mixer, drill...) makes it need more stress, which overloads the network.",
                        "Shafts, gears and other parts that need no stress are not affected by the drag.")
                .define("enabled", true);
        FREEZE_REQUIRE_COLD_BIOME = BUILDER
                .comment("Only freeze machines standing in a biome cold enough for snow (vanilla check).",
                        "Keeps desert and nether-like pockets from freezing when winter.mode is ALWAYS.")
                .define("require_cold_biome", true);
        FREEZE_SECONDS_TO_FREEZE = BUILDER
                .comment("Seconds for an exposed machine to go from 0% to 100% frost.")
                .defineInRange("seconds_to_freeze", 240, 10, 86_400);
        FREEZE_SECONDS_TO_MELT = BUILDER
                .comment("Seconds to go from 100% to 0% frost while protected by heat or a Frost Ward.")
                .defineInRange("seconds_to_melt", 20, 1, 86_400);
        FREEZE_SECONDS_TO_THAW = BUILDER
                .comment("Seconds to go from 100% to 0% frost under a roof but without heat.",
                        "Frost never grows there, but it does not vanish quickly either.")
                .defineInRange("seconds_to_thaw_sheltered", 150, 1, 86_400);
        FREEZE_DRAG_AT_FULL_FROST = BUILDER
                .comment("Stress multiplier for a consumer at 100% frost (scales linearly from 1.0).")
                .defineInRange("drag_at_full_frost", 3.0D, 1.0D, 10.0D);
        FREEZE_WARNING_THRESHOLD = BUILDER
                .comment("Frost fraction (0-1) from which the Engineer's Goggles show 'about to freeze'.")
                .defineInRange("warning_threshold", 0.75D, 0.0D, 1.0D);
        FREEZE_HEAT_RADIUS = BUILDER
                .comment("Blocks around a machine searched for a Create heat source that melts its frost.")
                .defineInRange("heat_radius", 3, 1, 8);
        FREEZE_HEAT_THRESHOLD = BUILDER
                .comment("Minimum Create heat value that protects (1 = fuelled Blaze Burner, 2 = superheated).")
                .defineInRange("heat_threshold", 1, 0, 10);
        FREEZE_WARD_RADIUS = BUILDER
                .comment("Blocks around a machine searched for a Frost Ward.")
                .defineInRange("ward_radius", 5, 1, 8);
        FREEZE_PARTICLES = BUILDER
                .comment("Show snowflake particles on machines that are close to freezing.")
                .define("particles", true);
        FREEZE_OVERLAY = BUILDER
                .comment("Client side: draw an icy layer over machines with frost. It grows thicker and more opaque as the frost rises.",
                        "Turn it off if it ever glitches with a shader pack.")
                .define("visual_overlay", true);
        FREEZE_OVERLAY_RANGE = BUILDER
                .comment("Client side: the icy layer is only drawn within this many blocks of the player.")
                .defineInRange("overlay_range", 48, 8, 128);
        BUILDER.pop();
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private HearthConfig() {
    }
}
