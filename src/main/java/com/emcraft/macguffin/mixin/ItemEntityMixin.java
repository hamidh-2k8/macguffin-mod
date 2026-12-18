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
 * spill its contents, so damage resistance by type alone is not enough.
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
	@Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
	private void macguffin$ignoreDamage(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
		if (MacGuffinProtection.isProtected((ItemEntity) (Object) this)) {
			cir.setReturnValue(false);
		}
	}
}
