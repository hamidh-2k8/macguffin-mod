package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinProtection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla item entities are removed through {@code Entity.remove} (void, {@code /kill}, despawn,
 * discard). {@code ItemEntity} doesn't declare these methods, so they are hooked here; both
 * handlers return immediately unless the entity is an item entity holding the MacGuffin.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(Entity.class)
public abstract class EntityMixin {
	/**
	 * Cancels destructive removal of a MacGuffin item entity.
	 *
	 * @param reason why vanilla is removing the entity
	 * @param ci the callback; cancelled to refuse the removal
	 */
	@Inject(method = "remove", at = @At("HEAD"), cancellable = true)
	private void macguffin$refuseDestruction(Entity.RemovalReason reason, CallbackInfo ci) {

		if ((Object) this instanceof ItemEntity item && MacGuffinProtection.shouldBlockRemoval(item, reason)) {
			ci.cancel();
		}
	}

	/**
	 * Parks a MacGuffin item entity instead of letting vanilla discard it below the world.
	 *
	 * @param ci the callback; cancelled to skip vanilla's void handling
	 */
	@Inject(method = "onBelowWorld", at = @At("HEAD"), cancellable = true)
	private void macguffin$holdInsteadOfVoid(CallbackInfo ci) {
		
		if ((Object) this instanceof ItemEntity item && MacGuffinProtection.isProtected(item)) {
			MacGuffinProtection.holdAboveVoid(item);
			ci.cancel();
		}
	}
}
