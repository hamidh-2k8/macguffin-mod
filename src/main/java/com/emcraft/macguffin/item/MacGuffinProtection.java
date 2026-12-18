package com.emcraft.macguffin.item;

import com.emcraft.macguffin.Macguffin;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Rules that keep a dropped MacGuffin from being destroyed or despawning.
 * Only ever applies to an item entity holding a non-empty MacGuffin stack.
 */
public final class MacGuffinProtection {
	/** Distance below the world's minimum height where a void-bound MacGuffin is parked. */
	private static final int VOID_HOLD_DEPTH = 32;

	private MacGuffinProtection() {
	}

	/** True if this item entity currently holds the MacGuffin. */
	public static boolean isProtected(ItemEntity entity) {
		return !entity.getItem().isEmpty() && entity.getItem().is(ModItems.MACGUFFIN);
	}

	/** Gives a loaded MacGuffin entity vanilla's unlimited lifetime (saved as Age = -32768). */
	public static void applyUnlimitedLifetime(ItemEntity entity) {
		if (isProtected(entity)) {
			entity.setUnlimitedLifetime();
		}
	}

	/**
	 * True if a removal must be refused. Chunk/player/dimension unloads are not destruction
	 * and pass. Pickup is allowed because vanilla empties the entity's stack before discarding.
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
	 * Void handling: instead of letting the entity be discarded, stop it and park it just below
	 * the world so it is kept (and no longer retriggers the void check).
	 * The final recovery destination is an open team decision.
	 */
	public static void holdAboveVoid(ItemEntity entity) {
		entity.setDeltaMovement(Vec3.ZERO);
		entity.setNoGravity(true);
		entity.setPos(entity.getX(), entity.level().getMinY() - VOID_HOLD_DEPTH, entity.getZ());
		Macguffin.LOGGER.warn("MacGuffin fell into the void and was held at {}", entity.position());
	}
}
