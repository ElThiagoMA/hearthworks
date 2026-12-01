package dev.hearthworks.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import dev.hearthworks.HearthConfig;
import dev.hearthworks.frost.FrostHolder;
import dev.hearthworks.frost.FrostLogic;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * Adds a frost level to every Create kinetic block entity: ticks it once per second on the server, saves and syncs
 * it, and describes it in the Engineer's Goggles tooltip.
 */
@Mixin(KineticBlockEntity.class)
public abstract class KineticBlockEntityMixin implements FrostHolder {

    private static final String FROST_TAG = "HearthworksFrost";

    @Unique
    private float hearthworks$frost;

    @Override
    public float hearthworks$getFrost() {
        return this.hearthworks$frost;
    }

    @Override
    public void hearthworks$setFrost(float frost) {
        this.hearthworks$frost = frost;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void hearthworks$tickFrost(CallbackInfo ci) {
        if (!HearthConfig.FREEZE_ENABLED.get()) {
            return;
        }
        KineticBlockEntity self = (KineticBlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level == null || level.isClientSide) {
            return;
        }
        BlockPos pos = self.getBlockPos();
        // Once per second, spread over the second so machines do not all scan on the same tick.
        if (Math.floorMod(level.getGameTime() + pos.hashCode(), 20L) != 0L) {
            return;
        }

        float before = this.hearthworks$frost;
        float after = FrostLogic.step(level, pos, before);
        this.hearthworks$frost = after;

        if (FrostLogic.syncChanged(before, after)) {
            self.sendData();
        }
        if (FrostLogic.networkChanged(before, after) && self.hasNetwork()) {
            // Capacity and stress are read through the KineticNetwork mixin, so the network must be recalculated.
            self.getOrCreateNetwork().updateNetwork();
        }
        if (after >= 0.5F && HearthConfig.FREEZE_PARTICLES.get() && level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                    3, 0.3D, 0.2D, 0.3D, 0.01D);
        }
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void hearthworks$writeFrost(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket,
            CallbackInfo ci) {
        if (this.hearthworks$frost > 0.0F) {
            compound.putFloat(FROST_TAG, this.hearthworks$frost);
        }
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void hearthworks$readFrost(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket,
            CallbackInfo ci) {
        this.hearthworks$frost = compound.contains(FROST_TAG) ? compound.getFloat(FROST_TAG) : 0.0F;
    }

    @Inject(method = "addToGoggleTooltip", at = @At("RETURN"), cancellable = true)
    private void hearthworks$frostTooltip(List<Component> tooltip, boolean isPlayerSneaking,
            CallbackInfoReturnable<Boolean> cir) {
        float frost = this.hearthworks$frost;
        if (frost < 0.05F) {
            return;
        }
        int percent = Math.round(frost * 100.0F);
        if (frost >= 0.995F) {
            tooltip.add(Component.literal("    ")
                    .append(Component.translatable("hearthworks.goggles.frozen").withStyle(ChatFormatting.RED)));
            tooltip.add(Component.literal("    ")
                    .append(Component.translatable("hearthworks.goggles.frozen.hint").withStyle(ChatFormatting.GRAY)));
        } else if (FrostLogic.isWarning(frost)) {
            tooltip.add(Component.literal("    ")
                    .append(Component.translatable("hearthworks.goggles.warning", percent).withStyle(ChatFormatting.GOLD)));
            tooltip.add(Component.literal("    ")
                    .append(Component.translatable("hearthworks.goggles.warning.hint").withStyle(ChatFormatting.GRAY)));
        } else {
            tooltip.add(Component.literal("    ")
                    .append(Component.translatable("hearthworks.goggles.frost", percent).withStyle(ChatFormatting.AQUA)));
        }
        cir.setReturnValue(true);
    }
}
