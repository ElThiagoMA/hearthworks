package dev.hearthworks.frost;

import com.simibubi.create.api.boiler.BoilerHeater;

import dev.hearthworks.EternalWinterModifier;
import dev.hearthworks.HearthBlocks;
import dev.hearthworks.HearthConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Rules for machine frost. Called once per second from the {@code KineticBlockEntity} mixin.
 * <p>
 * Why this model: in a permanent winter the cold itself is what breaks machines, but what actually piles up on an
 * open-air machine is snow and ice. So frost only <em>grows</em> on machines that are exposed to the sky. A roof stops
 * it growing. Heat (a fuelled Blaze Burner, or any block registered as a Create boiler heater) or a Frost Ward melts it
 * quickly. Frost then hits the machine in the way that matches what it is:
 * <ul>
 *   <li>a stress source loses capacity (an iced-up water wheel or windmill simply stops delivering),</li>
 *   <li>a stress consumer needs more stress (stiff, iced-up bearings), which overloads the network.</li>
 * </ul>
 */
public final class FrostLogic {

    /** Resolution used to decide when to resync clients and refresh the kinetic network (1/50 = 2%). */
    private static final float SYNC_STEPS = 50.0F;
    /** Resolution used to refresh the kinetic network (1/20 = 5%). */
    private static final float NETWORK_STEPS = 20.0F;

    private FrostLogic() {
    }

    /** Frost after one second. */
    public static float step(Level level, BlockPos pos, float frost) {
        float rate = growthPerSecond(level, pos);
        return clamp(frost + rate);
    }

    /**
     * Change in frost per second: positive while the machine is exposed to winter and unprotected, negative while it
     * is protected or sheltered.
     */
    private static float growthPerSecond(Level level, BlockPos pos) {
        boolean cold = isCold(level, pos);
        boolean exposed = cold && EternalWinterModifier.isExposed(level, pos);

        if (exposed) {
            if (isProtected(level, pos)) {
                return -1.0F / HearthConfig.FREEZE_SECONDS_TO_MELT.get();
            }
            return 1.0F / HearthConfig.FREEZE_SECONDS_TO_FREEZE.get();
        }
        return -1.0F / HearthConfig.FREEZE_SECONDS_TO_THAW.get();
    }

    /** Winter applies here, in a natural dimension, and (optionally) the biome can snow. */
    private static boolean isCold(Level level, BlockPos pos) {
        if (!level.dimensionType().natural()) {
            return false;
        }
        if (!EternalWinterModifier.isWinter(level, pos)) {
            return false;
        }
        return !HearthConfig.FREEZE_REQUIRE_COLD_BIOME.get() || level.getBiome(pos).value().coldEnoughToSnow(pos);
    }

    /** A Frost Ward within ward_radius, or a Create heat source within heat_radius. */
    public static boolean isProtected(Level level, BlockPos pos) {
        int heatRadius = HearthConfig.FREEZE_HEAT_RADIUS.get();
        int wardRadius = HearthConfig.FREEZE_WARD_RADIUS.get();
        int heatThreshold = HearthConfig.FREEZE_HEAT_THRESHOLD.get();
        int reach = Math.max(heatRadius, wardRadius);
        Block ward = HearthBlocks.FROST_WARD.get();

        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-reach, -reach, -reach), pos.offset(reach, reach, reach))) {
            if (!level.hasChunkAt(p)) {
                continue; // never force-load chunks from a scan
            }
            BlockState state = level.getBlockState(p);
            if (state.isAir()) {
                continue;
            }
            int distance = Math.max(Math.abs(p.getX() - pos.getX()),
                    Math.max(Math.abs(p.getY() - pos.getY()), Math.abs(p.getZ() - pos.getZ())));
            if (distance <= wardRadius && state.is(ward)) {
                return true;
            }
            if (distance <= heatRadius && BoilerHeater.findHeat(level, p, state) >= heatThreshold) {
                return true;
            }
        }
        return false;
    }

    /** Stress capacity left on a source at this frost level. */
    public static float capacityFactor(float frost) {
        return Math.max(0.0F, 1.0F - frost);
    }

    /** Stress a consumer needs at this frost level, relative to normal. */
    public static float stressFactor(float frost) {
        float drag = HearthConfig.FREEZE_DRAG_AT_FULL_FROST.get().floatValue();
        return 1.0F + (drag - 1.0F) * frost;
    }

    /**
     * True when a client sync is due because the visible frost percentage moved. Reaching exactly 100 % or 0 % always
     * counts: with plain rounding, 99 % and 100 % fall in the same step, so the last bit would never reach the client
     * and the goggles would stay stuck at 99 %.
     */
    public static boolean syncChanged(float before, float after) {
        return steppedChange(before, after, SYNC_STEPS);
    }

    /**
     * True when the kinetic network has to be recalculated because the frost effect moved a notch. Same extreme
     * handling as {@link #syncChanged}: a machine that just became fully frozen (or fully thawed) must be recomputed.
     */
    public static boolean networkChanged(float before, float after) {
        return steppedChange(before, after, NETWORK_STEPS);
    }

    private static boolean steppedChange(float before, float after, float steps) {
        if (before == after) {
            return false;
        }
        if (after >= 1.0F || after <= 0.0F) {
            return true;
        }
        return Math.round(before * steps) != Math.round(after * steps);
    }

    public static boolean isWarning(float frost) {
        return frost >= HearthConfig.FREEZE_WARNING_THRESHOLD.get().floatValue();
    }

    private static float clamp(float frost) {
        return Math.max(0.0F, Math.min(1.0F, frost));
    }
}
