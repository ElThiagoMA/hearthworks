package dev.hearthworks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import toughasnails.api.temperature.IPositionalTemperatureModifier;
import toughasnails.api.temperature.TemperatureLevel;

/**
 * Makes Tough As Nails read winter, whatever mod produces the snow.
 * <p>
 * Tough As Nails derives the ambient temperature from the biome's base climate value and only subtracts one level
 * while it snows. A snow-forcing mod may or may not change that base value, so this modifier caps the result
 * itself: exposed positions never get warmer than the configured level while winter is active.
 * <p>
 * Positions under a roof are left alone, so building a roof still matters.
 */
public final class EternalWinterModifier implements IPositionalTemperatureModifier {

    @Override
    public TemperatureLevel modify(Level level, BlockPos pos, TemperatureLevel current) {
        if (!HearthConfig.WINTER_ENABLED.get()) {
            return current;
        }
        // Same rule Tough As Nails uses: only natural dimensions (the Overworld) have weather-driven temperature.
        if (!level.dimensionType().natural()) {
            return current;
        }

        TemperatureLevel cap = HearthConfig.WINTER_OUTDOOR_LEVEL.get();
        if (current.ordinal() <= cap.ordinal()) {
            return current; // already as cold as the cap
        }
        if (!isWinter(level, pos) || !isExposed(level, pos)) {
            return current;
        }
        return cap;
    }

    public static boolean isWinter(Level level, BlockPos pos) {
        if (HearthConfig.WINTER_MODE.get() == HearthConfig.WinterMode.ALWAYS) {
            return true;
        }
        return level.isRaining() && level.getBiome(pos).value().coldEnoughToSnow(pos);
    }

    /** Same exposure test Tough As Nails uses for its rain modifier. */
    public static boolean isExposed(Level level, BlockPos pos) {
        return pos.getY() >= level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).below().getY();
    }
}
