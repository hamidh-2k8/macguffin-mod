package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents gold armor from protecting the MacGuffin
 * holder against piglin aggression.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(PiglinAi.class)
public abstract class PiglinAIMixin {

    @Inject(
        method = "isWearingSafeArmor",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void macguffin$ignoreGoldArmor(
            LivingEntity entity,
            CallbackInfoReturnable<Boolean> cir) {

        if (entity instanceof ServerPlayer player) {

            if (player.getInventory().contains(
                    MacGuffinContents::isOrHoldsMacGuffin)
                    || MacGuffinContents.isOrHoldsMacGuffin(
                            player.getOffhandItem())) {

                cir.setReturnValue(false);
            }
        }
    }
}
