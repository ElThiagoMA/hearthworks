package dev.hearthworks;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Blocks added by Hearthworks. */
public final class HearthBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Hearthworks.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Hearthworks.MOD_ID);

    /**
     * Keeps nearby Create machines free of frost without needing a roof or a Blaze Burner. The block has no logic of
     * its own: {@link dev.hearthworks.frost.FrostLogic} looks for it around each exposed machine.
     */
    public static final DeferredBlock<Block> FROST_WARD = BLOCKS.register("frost_ward",
            () -> new FrostWardBlock(BlockBehaviour.Properties.of()
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.COPPER)
                    .lightLevel(state -> 7)
                    .requiresCorrectToolForDrops()));

    public static final DeferredItem<BlockItem> FROST_WARD_ITEM = ITEMS.registerSimpleBlockItem("frost_ward", FROST_WARD);

    private HearthBlocks() {
    }
}
