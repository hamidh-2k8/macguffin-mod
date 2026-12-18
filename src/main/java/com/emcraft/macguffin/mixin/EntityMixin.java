package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinProtection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla item entities are removed through Entity.remove (void, /kill, despawn, discard).
 * ItemEntity doesn't declare these methods, so they are hooked here and only act on the MacGuffin.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {
	@Inject(method = "remove", at = @At("HEAD"), cancellable = true)
	private void macguffin$refuseDestruction(Entity.RemovalReason reason, CallbackInfo ci) {
		if ((Object) this instanceof ItemEntity item && MacGuffinProtection.shouldBlockRemoval(item, reason)) {
			ci.cancel();
		}
	}

	@Inject(method = "onBelowWorld", at = @At("HEAD"), cancellable = true)
	private void macguffin$holdInsteadOfVoid(CallbackInfo ci) {
		if ((Object) this instanceof ItemEntity item && MacGuffinProtection.isProtected(item)) {
			MacGuffinProtection.holdAboveVoid(item);
			ci.cancel();
		}
	}
}
