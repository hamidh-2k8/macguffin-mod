package com.emcraft.macguffin.item;

import com.emcraft.macguffin.Macguffin;
import com.emcraft.macguffin.server.PendingReturns;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Rules that keep a dropped MacGuffin from being lost.
 *
 * <p>When something would destroy it (damage, {@code /kill}, the void), the MacGuffin is returned
 * to the player who last held it: straight into their inventory if they are online and alive,
 * otherwise kept in the world's saved data until they next join or respawn. If no holder is known
 * it simply survives (and, in the void, is parked). Applies only to an item entity holding a
 * non-empty MacGuffin stack; every other entity is unaffected. Server side only.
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
	 * Checks whether a removal is destructive. Only {@code KILLED} and {@code DISCARDED} count;
	 * chunk, player and dimension unloads pass. Pickup passes because vanilla empties the entity's
	 * stack before discarding it.
	 *
	 * @param entity the item entity being removed
	 * @param reason why vanilla is removing it
	 * @return {@code true} if this is a destructive removal of a MacGuffin
	 */
	public static boolean isDestructiveRemoval(ItemEntity entity, Entity.RemovalReason reason) {
		boolean destructive = reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED;
		return destructive && isProtected(entity);
	}

	/**
	 * Takes the MacGuffin out of the item entity and returns it to the player who last held it,
	 * then removes the (now empty) entity. The stack, and so its identity and contents, is moved,
	 * not copied.
	 *
	 * <p>An online, living holder receives it at once (dropped at their feet if their inventory is
	 * full). An offline or dead holder gets it stored in the world's saved data until they next join
	 * or respawn. Does nothing if no holder is recorded.
	 *
	 * @param entity the MacGuffin item entity that is about to be lost
	 * @return {@code true} if the stack was handed off and the entity removed; {@code false} if no
	 *         holder is known, in which case the caller should keep the entity alive
	 */
	public static boolean returnToHolder(ItemEntity entity) {
		if (!(entity.level() instanceof ServerLevel level) || !isProtected(entity)) {
			return false;
		}
		ItemStack stack = entity.getItem();
		Optional<UUID> holderId = MacGuffinIdentity.readLastHolder(stack);
		if (holderId.isEmpty()) {
			return false;
		}

		MinecraftServer server = level.getServer();
		entity.setItem(ItemStack.EMPTY); // empty first so the removal below isn't treated as destruction
		entity.discard();

		ServerPlayer holder = server.getPlayerList().getPlayer(holderId.get());
		if (holder != null && holder.isAlive() && BundleDelivery.give(holder, stack)) {
			holder.sendOverlayMessage(Component.translatable("message.macguffin.returned"));
			Macguffin.LOGGER.warn("Returned the MacGuffin to {}", holderId.get());
		} else {
			PendingReturns.stash(server, holderId.get(), stack);
		}
		return true;
	}

	/**
	 * Void handling when no holder is known: stops the entity and parks it 32 blocks below the
	 * world's minimum height with gravity off, instead of letting vanilla discard it. This is not a
	 * recovery; the item is effectively out of reach until an admin retrieves it.
	 *
	 * @param entity the MacGuffin item entity that fell out of the world
	 */
	public static void holdAboveVoid(ItemEntity entity) {
		entity.setDeltaMovement(Vec3.ZERO);
		entity.setNoGravity(true);
		entity.setPos(entity.getX(), entity.level().getMinY() - VOID_HOLD_DEPTH, entity.getZ());
		Macguffin.LOGGER.warn("MacGuffin fell into the void with no known holder and was held at {}", entity.position());
	}
}
