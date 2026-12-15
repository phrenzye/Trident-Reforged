package dev.phrenzye.tridentreforged.mixin;

import dev.phrenzye.tridentreforged.config.TridentReforgedConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownTrident.class)
public abstract class ThrownTridentMixin {
    @Unique
    private boolean tridentReforged$voidTriggeredReturn;

    @Unique
    private Entity tridentReforged$hitTarget;
    /**
     * At Y <= -60, mark only Loyalty tridents as having dealt damage.
     * This activates the existing vanilla return-to-owner branch on this tick.
     * The separate EntityVoidMixin handles the emergency removal boundary at Y < -200.
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void tridentReforged$startLoyaltyReturnAtDepth(CallbackInfo ci) {
        ThrownTrident trident = (ThrownTrident) (Object) this;

        if (!(trident.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        int returnAcceleration = EnchantmentHelper.getTridentReturnToOwnerAcceleration(
            serverLevel,
            trident.getWeaponItem(),
            trident
        );

        if (returnAcceleration <= 0) {
            return;
        }

        if (trident.getY() <= -60.0D) {
            tridentReforged$voidTriggeredReturn = true;
            ((ThrownTridentAccessor) this).tridentReforged$setDealtDamage(true);
        }
    }


    /** Doubles the Loyalty acceleration term without multiplying the already accumulated velocity. */
    @ModifyArg(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/phys/Vec3;scale(D)Lnet/minecraft/world/phys/Vec3;",
            ordinal = 1
        ),
        index = 0
    )
    private double tridentReforged$doubleReturnAcceleration(double acceleration) {
        boolean accelerate = TridentReforgedConfig.isAcceleratedReturnEnabled()
            || (TridentReforgedConfig.isAcceleratedReturnAfterVoidEnabled() && tridentReforged$voidTriggeredReturn);
        return accelerate ? acceleration * 2.0D : acceleration;
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void tridentReforged$captureHitTarget(EntityHitResult hitResult, CallbackInfo ci) {
        tridentReforged$hitTarget = hitResult.getEntity();
    }

    /** Applies the configurable Impaling bonus only to thrown tridents. */
    @ModifyArg(
        method = "onHitEntity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
        ),
        index = 1
    )
    private float tridentReforged$configureImpalingDamage(float damage) {
        float existingBonus = Math.max(0.0F, damage - 8.0F);

        if (!TridentReforgedConfig.doesImpalingAffectAllEntities()
            && !BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(tridentReforged$hitTarget.getType()).is(net.minecraft.tags.EntityTypeTags.SENSITIVE_TO_IMPALING)) {
            return damage - existingBonus;
        }

        float configuredPerLevel = TridentReforgedConfig.getImpalingDamagePerLevel();
        return damage - existingBonus + existingBonus * (configuredPerLevel / 1.5F);
    }
}
