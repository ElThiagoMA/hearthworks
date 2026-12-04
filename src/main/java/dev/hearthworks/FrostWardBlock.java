package dev.hearthworks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import dev.hearthworks.client.FrostWardEffects;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Frost Ward. It has no logic of its own ({@link dev.hearthworks.frost.FrostLogic} looks for it around each
 * exposed machine); this class only adds the ambient animation: a slow ring of snowflakes around the block and the
 * odd spark rising from it. The texture itself is animated through its .mcmeta file. The heavier effect (heat streams, meltwater, the
 * expanding ring) lives in {@link FrostWardEffects}.
 */
public class FrostWardBlock extends Block implements EntityBlock {

    public FrostWardBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FrostWardBlockEntity(pos, state);
    }

    /** Client only: the thawing animation. The server has nothing to tick here. */
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!level.isClientSide || type != HearthBlockEntities.FROST_WARD.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> FrostWardEffects.tick(lvl, pos);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double cx = pos.getX() + 0.5D;
        double cz = pos.getZ() + 0.5D;

        if (random.nextInt(3) == 0) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double radius = 0.55D + random.nextDouble() * 0.25D;
            level.addParticle(ParticleTypes.SNOWFLAKE,
                    cx + Math.cos(angle) * radius,
                    pos.getY() + 0.1D + random.nextDouble() * 0.8D,
                    cz + Math.sin(angle) * radius,
                    0.0D, 0.015D, 0.0D);
        }
        if (random.nextInt(10) == 0) {
            level.addParticle(ParticleTypes.END_ROD,
                    cx + (random.nextDouble() - 0.5D) * 0.6D,
                    pos.getY() + 1.0D,
                    cz + (random.nextDouble() - 0.5D) * 0.6D,
                    0.0D, 0.03D, 0.0D);
        }
    }
}
