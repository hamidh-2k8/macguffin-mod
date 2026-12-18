package com.emcraft.macguffin.item;

import com.emcraft.macguffin.Macguffin;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Rules that keep a dropped MacGuffin from being destroyed or despawning.
 *
 * <p>Applies only to an item entity holding a non-empty MacGuffin stack; every other entity is
 * unaffected. Intended for the logical server; the mixins that call it are listed in
 * {@code macguffin.mixins.json}.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class MacGuffinProtection {
	/** Distance below the world's minimum height where a void-bound MacGuffin is parked. */
	private static final int VOID_HOLD_DEPTH = 32;

	private MacGuffinProtection() {
	}

	/**
	 * Checks whether an item entity currently holds the MacGuffin.
	 *
	 * @param entity the item entity to check
	 * @return {@code true} if its stack is non-empty and is the MacGuffin item
	 */
	public static boolean isProtected(ItemEntity entity) {
		return !entity.getItem().isEmpty() && entity.getItem().is(ModItems.MACGUFFIN);
	}

	/**
	 * Gives a MacGuffin entity vanilla's unlimited lifetime (saved as {@code Age = -32768}).
	 * Does nothing for any other item entity.
	 *
	 * @param entity a newly loaded item entity
	 */
	public static void applyUnlimitedLifetime(ItemEntity entity) {
		if (isProtected(entity)) {
			entity.setUnlimitedLifetime();
		}
	}

	/**
	 * Decides whether a removal must be refused. Only {@code KILLED} and {@code DISCARDED}
	 * count as destruction; chunk, player and dimension unloads pass. Pickup passes because
	 * vanilla empties the entity's stack before discarding it.
	 *
	 * @param entity the item entity being removed
	 * @param reason why vanilla is removing it
	 * @return {@code true} if the removal must be cancelled (a warning is logged)
	 */
	public static boolean shouldBlockRemoval(ItemEntity entity, Entity.RemovalReason reason) {
		boolean destructive = reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED;

		if (destructive && isProtected(entity)) {
			Macguffin.LOGGER.warn("Blocked removal ({}) of the MacGuffin item entity at {}", reason, entity.position());
			return true;
		}
		
		return false;
	}

	/**
	 * Void handling: stops the entity and parks it 32 blocks below the
	 * world's minimum height with gravity off, instead of letting vanilla discard it. This
	 * keeps it from retriggering the void check; it is not a recovery. The final destination
	 * is an open team decision (despite the name, the item is parked below the world).
	 *
	 * @param entity the MacGuffin item entity that fell out of the world
	 */
	public static void holdAboveVoid(ItemEntity entity) {
		entity.setDeltaMovement(Vec3.ZERO);
		entity.setNoGravity(true);
		entity.setPos(entity.getX(), entity.level().getMinY() - VOID_HOLD_DEPTH, entity.getZ());
		Macguffin.LOGGER.warn("MacGuffin fell into the void and was held at {}", entity.position());
	}
}
