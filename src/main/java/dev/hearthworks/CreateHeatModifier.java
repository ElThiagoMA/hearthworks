package dev.hearthworks;

import com.simibubi.create.api.boiler.BoilerHeater;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import toughasnails.api.temperature.IPositionalTemperatureModifier;
import toughasnails.api.temperature.TemperatureHelper;
import toughasnails.api.temperature.TemperatureLevel;
import toughasnails.temperature.AreaFill;

/**
 * Lets Create heat warm players through Tough As Nails.
 * <p>
 * Why this exists: Create has no Tough As Nails integration, and Tough As Nails' {@code heating_blocks} tag does not
 * contain the Blaze Burner. Adding the burner to that tag would not work either, because Tough As Nails decides
 * "is it lit?" by looking for a handful of property names (lit, powered, enabled, active, on) and the burner's
 * property is called {@code blaze}, so an empty burner would count as a heater.
 * <p>
 * Instead this reads Create's own {@link BoilerHeater} registry. Blaze Burner heat is: 0 smouldering (no fuel),
 * 1 fuelled, 2 superheated; other mods can register their own heaters.
 * <p>
 * The search uses Tough As Nails' own air-connected {@link AreaFill} (same range as its campfire logic), so heat does
 * not pass through walls. Both the solid and the passable callbacks are checked because a Blaze Burner's side faces are
 * not full, so the fill treats it as passable from some directions.
 */
public final class CreateHeatModifier implements IPositionalTemperatureModifier {

    @Override
    public TemperatureLevel modify(Level level, BlockPos pos, TemperatureLevel current) {
        if (!HearthConfig.CREATE_HEAT_ENABLED.get() || current == TemperatureLevel.HOT) {
            return current;
        }

        // Same convention as Tough As Nails: start from the block above when the position is obstructed.
        BlockPos origin = level.isEmptyBlock(pos) ? pos : pos.above();

        HeatFinder finder = new HeatFinder();
        AreaFill.fill(level, origin, finder);

        int bonus = bonusFor(finder.hottest);
        return bonus > 0 ? current.increment(bonus) : current;
    }

    private static int bonusFor(float heat) {
        if (heat >= HearthConfig.STRONG_HEAT_THRESHOLD.get()) {
            return HearthConfig.STRONG_HEAT_BONUS.get();
        }
        if (heat >= HearthConfig.LIT_HEAT_THRESHOLD.get()) {
            return HearthConfig.LIT_HEAT_BONUS.get();
        }
        return 0;
    }

    /** Remembers the strongest Create heat found while the fill walks the connected space. */
    private static final class HeatFinder implements AreaFill.PositionChecker {
        float hottest = BoilerHeater.NO_HEAT;

        @Override
        public void onSolid(Level level, AreaFill.FillPos fillPos) {
            consider(level, fillPos.pos());
        }

        @Override
        public void onPassable(Level level, AreaFill.FillPos fillPos) {
            consider(level, fillPos.pos());
        }

        private void consider(Level level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                return; // cheap exit: almost every checked position is air
            }
            if (TemperatureHelper.isHeatingBlock(state)) {
                return; // Tough As Nails already applies its own bonus for these (campfire, lava, ...)
            }
            float heat = BoilerHeater.findHeat(level, pos, state);
            if (heat > hottest) {
                hottest = heat;
            }
        }
    }
}
