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
	 * Intercepts destructive removal of a MacGuffin item entity: returns it to its last holder, or
	 * (if none is known) refuses the removal.
	 *
	 * @param reason why vanilla is removing the entity
	 * @param ci the callback; cancelled to refuse the removal
	 */
	@Inject(method = "remove", at = @At("HEAD"), cancellable = true)
	private void macguffin$returnInsteadOfRemove(Entity.RemovalReason reason, CallbackInfo ci) {
		if ((Object) this instanceof ItemEntity item && MacGuffinProtection.isDestructiveRemoval(item, reason)
				&& !MacGuffinProtection.returnToHolder(item)) {
			ci.cancel();
		}
	}

	/**
	 * Void handling: returns a MacGuffin to its last holder, or parks it if none is known, instead
	 * of letting vanilla discard it below the world.
	 *
	 * @param ci the callback; cancelled to skip vanilla's void handling
	 */
	@Inject(method = "onBelowWorld", at = @At("HEAD"), cancellable = true)
	private void macguffin$returnInsteadOfVoid(CallbackInfo ci) {
		if ((Object) this instanceof ItemEntity item && MacGuffinProtection.isProtected(item)) {
			if (!MacGuffinProtection.returnToHolder(item)) {
				MacGuffinProtection.holdAboveVoid(item);
			}
			ci.cancel();
		}
	}
}
