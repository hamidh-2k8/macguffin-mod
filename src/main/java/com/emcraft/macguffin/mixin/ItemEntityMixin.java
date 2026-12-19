package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinProtection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The MacGuffin takes no damage at all. Vanilla's destroyed path would empty a bundle and
 * spill its contents, so damage resistance by type alone is not enough. Anything that would have
 * damaged it sends it back to its last holder instead.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
	/**
	 * Rejects all damage to a MacGuffin item entity and returns it to its last holder if known.
	 *
	 * @param level the level
	 * @param source the damage source
	 * @param damage the damage amount
	 * @param cir the callback; set to {@code false} (damage not applied) for a MacGuffin
	 */
	@Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
	private void macguffin$returnInsteadOfDamage(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
		ItemEntity self = (ItemEntity) (Object) this;
		if (MacGuffinProtection.isProtected(self)) {
			MacGuffinProtection.returnToHolder(self);
			cir.setReturnValue(false);
		}
	}
}
