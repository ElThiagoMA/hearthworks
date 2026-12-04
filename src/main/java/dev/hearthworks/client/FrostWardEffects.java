package dev.hearthworks.client;

import java.util.List;

import org.joml.Vector3f;

import dev.hearthworks.HearthConfig;
import dev.hearthworks.frost.FrostHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Client only. The Frost Ward's animation, run every tick from its block entity ticker:
 * <ul>
 *   <li>an icy ring that sweeps outwards over the ground up to the ward radius (slow when idle, faster and with a
 *       soft chime while something is being thawed);</li>
 *   <li>for every frosted machine inside the ward's reach, warm sparks that travel from the ward to the machine;</li>
 *   <li>on the machine itself, meltwater dripping and a little steam, stronger the more frost it still carries.</li>
 * </ul>
 * Nothing here touches game state, and it only runs when the player is close enough to see it.
 */
public final class FrostWardEffects {

    private static final double VIEW_DISTANCE = 20.0D;
    private static final int RING_PERIOD_IDLE = 80;
    private static final int RING_PERIOD_ACTIVE = 40;

    private static final DustParticleOptions RING = new DustParticleOptions(new Vector3f(0.62F, 0.88F, 1.0F), 1.0F);
    private static final DustParticleOptions HEAT = new DustParticleOptions(new Vector3f(1.0F, 0.72F, 0.30F), 0.8F);

    private FrostWardEffects() {
    }

    public static void tick(Level level, BlockPos wardPos) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.isPaused() || !HearthConfig.FREEZE_OVERLAY.get()) {
            return;
        }
        double cx = wardPos.getX() + 0.5D;
        double cy = wardPos.getY() + 0.5D;
        double cz = wardPos.getZ() + 0.5D;
        if (minecraft.player.distanceToSqr(cx, cy, cz) > VIEW_DISTANCE * VIEW_DISTANCE) {
            return;
        }

        RandomSource random = level.getRandom();
        long time = level.getGameTime();
        int radius = HearthConfig.FREEZE_WARD_RADIUS.get();
        boolean active = false;

        List<BlockEntity> machines = FrostOverlayRenderer.frostedMachines();
        for (BlockEntity machine : machines) {
            if (machine.isRemoved() || !(machine instanceof FrostHolder holder)) {
                continue;
            }
            BlockPos pos = machine.getBlockPos();
            if (chebyshev(pos, wardPos) > radius) {
                continue;
            }
            float frost = holder.hearthworks$getFrost();
            if (frost <= 0.02F) {
                continue;
            }
            active = true;
            heatStream(level, wardPos, pos, time, random);
            meltwater(level, machine.getBlockState(), pos, frost, random);
        }

        int period = active ? RING_PERIOD_ACTIVE : RING_PERIOD_IDLE;
        long step = time % period;
        if (active && step == 0) {
            level.playLocalSound(cx, cy, cz, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.3F, 0.7F, false);
        }
        ring(level, wardPos, radius, (float) step / period, random);
    }

    /** One spark per tick walking from the top of the ward to the machine, plus a short trail left behind it. */
    private static void heatStream(Level level, BlockPos ward, BlockPos machine, long time, RandomSource random) {
        for (int i = 0; i < 2; i++) {
            float phase = Math.floorMod(time + machine.hashCode() * 3L + i * 6L, 12L) / 12.0F;
            double x = lerp(phase, ward.getX() + 0.5D, machine.getX() + 0.5D);
            double y = lerp(phase, ward.getY() + 1.15D, machine.getY() + 0.6D) + Math.sin(phase * Math.PI) * 0.6D;
            double z = lerp(phase, ward.getZ() + 0.5D, machine.getZ() + 0.5D);
            level.addParticle(HEAT, x + jitter(random, 0.05D), y + jitter(random, 0.05D), z + jitter(random, 0.05D),
                    0.0D, 0.0D, 0.0D);
        }
    }

    /** Drips and steam on the machine, more of both while a lot of frost is left. */
    private static void meltwater(Level level, BlockState state, BlockPos pos, float frost, RandomSource random) {
        VoxelShape shape = state.getShape(level, pos);
        double minX = 0.1D, maxX = 0.9D, minZ = 0.1D, maxZ = 0.9D, top = 0.95D;
        if (!shape.isEmpty()) {
            minX = shape.min(Direction.Axis.X);
            maxX = shape.max(Direction.Axis.X);
            minZ = shape.min(Direction.Axis.Z);
            maxZ = shape.max(Direction.Axis.Z);
            top = shape.max(Direction.Axis.Y);
        }
        double x = pos.getX() + minX + random.nextDouble() * (maxX - minX);
        double z = pos.getZ() + minZ + random.nextDouble() * (maxZ - minZ);
        double y = pos.getY() + top;

        if (random.nextFloat() < 0.15F + 0.5F * frost) {
            level.addParticle(ParticleTypes.FALLING_WATER, x, y - 0.05D, z, 0.0D, 0.0D, 0.0D);
        }
        if (random.nextFloat() < 0.04F + 0.12F * frost) {
            level.addParticle(ParticleTypes.CLOUD, x, y, z, 0.0D, 0.03D, 0.0D);
        }
    }

    /** A ring of icy dust at the given fraction (0..1) of the ward radius, hugging the ground. */
    private static void ring(Level level, BlockPos ward, int radius, float progress, RandomSource random) {
        double r = 0.7D + progress * (radius + 0.5D - 0.7D);
        int points = Math.min(28, (int) (r * 6.0D) + 6);
        double offset = random.nextDouble() * Math.PI * 2.0D;
        BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
        for (int i = 0; i < points; i++) {
            double angle = offset + i * (Math.PI * 2.0D / points);
            double x = ward.getX() + 0.5D + Math.cos(angle) * r;
            double z = ward.getZ() + 0.5D + Math.sin(angle) * r;
            double y = groundY(level, probe, floor(x), ward.getY(), floor(z));
            level.addParticle(RING, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }

    /** Top of the highest solid block within a few blocks of the ward's height, so the ring follows the terrain. */
    private static double groundY(Level level, BlockPos.MutableBlockPos probe, int x, int baseY, int z) {
        for (int dy = 2; dy >= -3; dy--) {
            probe.set(x, baseY + dy, z);
            VoxelShape shape = level.getBlockState(probe).getCollisionShape(level, probe);
            if (!shape.isEmpty()) {
                return probe.getY() + shape.max(Direction.Axis.Y) + 0.08D;
            }
        }
        return baseY + 0.1D;
    }

    private static int chebyshev(BlockPos a, BlockPos b) {
        return Math.max(Math.abs(a.getX() - b.getX()),
                Math.max(Math.abs(a.getY() - b.getY()), Math.abs(a.getZ() - b.getZ())));
    }

    private static double jitter(RandomSource random, double amount) {
        return (random.nextDouble() - 0.5D) * 2.0D * amount;
    }

    private static double lerp(double t, double a, double b) {
        return a + (b - a) * t;
    }

    private static int floor(double v) {
        return (int) Math.floor(v);
    }
}
