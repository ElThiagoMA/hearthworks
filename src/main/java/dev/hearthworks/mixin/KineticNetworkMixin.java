package dev.hearthworks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import dev.hearthworks.HearthConfig;
import dev.hearthworks.frost.FrostHolder;
import dev.hearthworks.frost.FrostLogic;

/**
 * Applies frost where Create adds up a network's books: iced-up sources provide less capacity, iced-up consumers ask
 * for more stress. Create calls these two methods only for sources and members respectively.
 */
@Mixin(KineticNetwork.class)
public abstract class KineticNetworkMixin {

    @Inject(method = "getActualCapacityOf", at = @At("RETURN"), cancellable = true)
    private void hearthworks$frostCapacity(KineticBlockEntity be, CallbackInfoReturnable<Float> cir) {
        if (!HearthConfig.FREEZE_ENABLED.get() || !(be instanceof FrostHolder holder)) {
            return;
        }
        float frost = holder.hearthworks$getFrost();
        if (frost > 0.0F) {
            cir.setReturnValue(cir.getReturnValueF() * FrostLogic.capacityFactor(frost));
        }
    }

    @Inject(method = "getActualStressOf", at = @At("RETURN"), cancellable = true)
    private void hearthworks$frostStress(KineticBlockEntity be, CallbackInfoReturnable<Float> cir) {
        if (!HearthConfig.FREEZE_ENABLED.get() || !(be instanceof FrostHolder holder)) {
            return;
        }
        float frost = holder.hearthworks$getFrost();
        if (frost > 0.0F) {
            cir.setReturnValue(cir.getReturnValueF() * FrostLogic.stressFactor(frost));
        }
    }
}
