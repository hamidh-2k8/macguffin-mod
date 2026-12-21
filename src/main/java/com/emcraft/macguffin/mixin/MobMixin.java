package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mobs can't pick up the MacGuffin (or anything holding it); only players can.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(Mob.class)
public abstract class MobMixin {
	/**
	 * Skips the mob's pickup of an item entity when it is, or holds, a MacGuffin.
	 *
	 * @param mob the mob
	 * @param level the level
	 * @param entity the item entity in reach
	 * @param original the original pickup call
	 */
	@WrapOperation(
		method = "aiStep",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Mob;pickUpItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/item/ItemEntity;)V"
		)
	)
	private void macguffin$blockMobPickup(Mob mob, ServerLevel level, ItemEntity entity, Operation<Void> original) {
		if (MacGuffinContents.isOrHoldsMacGuffin(entity.getItem())) {
			return;
		}
		original.call(mob, level, entity);
	}
}
