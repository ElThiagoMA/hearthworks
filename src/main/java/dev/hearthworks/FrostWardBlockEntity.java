package dev.hearthworks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Holds nothing. It exists only so the Frost Ward can have a per-tick client ticker for its effects (the thawing
 * animation); {@link dev.hearthworks.frost.FrostLogic} still does all the actual work.
 */
public class FrostWardBlockEntity extends BlockEntity {

    public FrostWardBlockEntity(BlockPos pos, BlockState state) {
        super(HearthBlockEntities.FROST_WARD.get(), pos, state);
    }
}
