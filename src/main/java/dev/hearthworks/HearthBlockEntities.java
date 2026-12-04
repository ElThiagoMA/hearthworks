package dev.hearthworks;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Block entity types added by Hearthworks. */
public final class HearthBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Hearthworks.MOD_ID);

    public static final Supplier<BlockEntityType<FrostWardBlockEntity>> FROST_WARD = TYPES.register("frost_ward",
            () -> BlockEntityType.Builder.of(FrostWardBlockEntity::new, HearthBlocks.FROST_WARD.get()).build(null));

    private HearthBlockEntities() {
    }
}
