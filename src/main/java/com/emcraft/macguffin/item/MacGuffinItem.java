package com.emcraft.macguffin.item;

import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * The singleton MacGuffin: a bundle with vanilla storage behavior.
 *
 * <p>Using it in the world asks the server to duplicate it (see the client {@code DupeRequests} and
 * server {@code DupeResponder}) instead of throwing out its contents; inventory-UI clicks keep
 * vanilla bundle behavior. It also remembers which player last held it, so it can be returned to
 * them if it would otherwise be destroyed.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public class MacGuffinItem extends BundleItem {
	/**
	 * Called on the client when the item is used. Defaults to doing nothing and is set by the client
	 * entrypoint, so this common class never references client-only code.
	 */
	public static volatile Consumer<InteractionHand> clientUseHook = hand -> {};

	/**
	 * Creates the item.
	 *
	 * @param properties item properties, including the registry id
	 */
	public MacGuffinItem(Properties properties) {
		super(properties);
	}

	/**
	 * Asks the server for a duplication (client side only) and never calls {@code super}, so
	 * vanilla's "hold to throw out contents" never starts. The server does nothing here: it acts
	 * on the request packet, which it validates itself.
	 *
	 * @param level the level of the user
	 * @param player the user
	 * @param hand the hand holding the item
	 * @return always {@code CONSUME} (no swing, no further use)
	 */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide()) {
			clientUseHook.accept(hand);
		}
		return InteractionResult.CONSUME;
	}

	/**
	 * Remembers the player carrying the stack. Runs on the server for items in a player's inventory;
	 * the stack is only changed when the holder differs from the recorded one.
	 *
	 * @param stack the stack being ticked
	 * @param level the level
	 * @param owner the entity carrying it
	 * @param slot the equipment slot it is in, or {@code null}
	 */
	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		super.inventoryTick(stack, level, owner, slot);
		if (owner instanceof ServerPlayer player
				&& !MacGuffinIdentity.readLastHolder(stack).filter(player.getUUID()::equals).isPresent()) {
			MacGuffinIdentity.writeLastHolder(stack, player.getUUID());
		}
	}
}
