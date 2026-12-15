package dev.phrenzye.tridentreforged.mixin;

import dev.phrenzye.tridentreforged.config.TridentReforgedConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityVoidMixin {
    /**
     * Vanilla calls onBelowWorld() at its normal lower-world threshold.
     * Cancel that removal only for thrown tridents with active Loyalty, and only
     * while Y is at or above -200. At Y < -200 vanilla removal proceeds.
     * This hook does not initiate the return; that is handled independently at Y <= -60.
     */
    @Inject(method = "onBelowWorld", at = @At("HEAD"), cancellable = true)
    private void tridentReforged$protectLoyaltyTridentUntilMinus200(CallbackInfo ci) {
        Object self = this;

        if (!TridentReforgedConfig.isLoyaltyVoidproofEnabled()) {
            return;
        }

        if (!(self instanceof ThrownTrident trident)) {
            return;
        }

        if (trident.getY() < -200.0D) {
            return;
        }

        if (!(trident.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        int returnAcceleration = EnchantmentHelper.getTridentReturnToOwnerAcceleration(
            serverLevel,
            trident.getWeaponItem(),
            trident
        );

        if (returnAcceleration > 0) {
            ci.cancel();
        }
    }
}
