package com.emcraft.macguffin.item;

import com.emcraft.macguffin.Macguffin;
import com.emcraft.macguffin.api.MacGuffinGameState;
import com.emcraft.macguffin.api.MacGuffinServices;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.level.Level;

/**
 * The singleton MacGuffin: a bundle with vanilla storage behavior.
 *
 * <p>Using it in the world attempts a duplication instead of throwing out its contents;
 * inventory-UI clicks keep vanilla bundle behavior. All duplication work runs on the logical
 * server, and whether an attempt is allowed is decided by the installed
 * {@link MacGuffinGameState}.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public class MacGuffinItem extends BundleItem {
	/**
	 * Creates the item.
	 *
	 * @param properties item properties, including the registry id
	 */
	public MacGuffinItem(Properties properties) {
		super(properties);
	}

	/**
	 * Attempts one duplication. Never calls {@code super}, so vanilla's "hold to throw out
	 * contents" never starts, even when the attempt is denied.
	 *
	 * <p>On the client this does nothing and returns {@code CONSUME} (no swing); the server
	 * decides. Denied attempts leave the item and its contents unchanged.
	 *
	 * @param level the level of the user
	 * @param player the user
	 * @param hand the hand holding the item
	 * @return {@code SUCCESS_SERVER} if a bundle was delivered, {@code FAIL} if the server denied
	 *         the attempt, {@code CONSUME} on the client
	 */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.CONSUME;
		}

		ItemStack held = player.getItemInHand(hand);
		return duplicate(serverPlayer, held) ? InteractionResult.SUCCESS_SERVER : InteractionResult.FAIL;
	}

	/**
	 * Runs one duplication attempt: validates the held stack, builds an ordinary bundle with a
	 * copy of the contents, and asks the game state to authorize and deliver it.
	 *
	 * <p>If the game state throws, the attempt is treated as unavailable and is not retried,
	 * since delivery may or may not have happened.
	 *
	 * @param player the server-side player using the item
	 * @param held the stack being used
	 * @return {@code true} only if the game state reported success
	 */
	private static boolean duplicate(ServerPlayer player, ItemStack held) {
		BundleContents contents = held.get(DataComponents.BUNDLE_CONTENTS);
		if (!held.is(ModItems.MACGUFFIN) || contents == null || contents.isEmpty()) {
			message(player, "empty");
			return false;
		}

		if (MacGuffinContents.containsMacGuffin(contents)) {
			message(player, "nested");
			return false;
		}

		// Fresh ordinary bundle; ItemStackTemplate entries are immutable, so sharing them is safe.
		ItemStack copy = new ItemStack(Items.BUNDLE);
		copy.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(List.copyOf(contents.items())));

		BooleanSupplier deliver = () -> deliver(player, copy);
		MacGuffinGameState.Result result;

		try {
			result = MacGuffinServices.gameState().tryDuplicate(player.getUUID(), deliver);
		} catch (RuntimeException e) {
			// Fail closed: never retry, since delivery may or may not have happened.
			Macguffin.LOGGER.error("MacGuffin duplication failed with an exception", e);
			message(player, "unavailable");
			return false;
		}

		switch (result.status()) {
			case SUCCESS -> {
				message(player, "success");
				player.playSound(SoundEvents.BUNDLE_INSERT, 1.0F, 1.0F);
				return true;
			}
			case COOLDOWN_ACTIVE -> player.sendOverlayMessage(Component.translatable(
					"message.macguffin.cooldown", DurationFormat.format(result.remainingCooldownMillis())));
			case NOT_HOLDER -> message(player, "not_holder");
			case DELIVERY_FAILED -> message(player, "delivery_failed");
			case UNAVAILABLE -> message(player, "unavailable");
		}
		player.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
		return false;
	}

	/**
	 * Delivers the new bundle: inserted if a main-inventory slot is free, otherwise dropped.
	 * Bundles stack to one, so it is never both.
	 *
	 * @param player the receiving player
	 * @param bundle the bundle to deliver
	 * @return {@code true} if the bundle was inserted or dropped; {@code false} only if the drop
	 *         produced no item entity
	 */
	private static boolean deliver(ServerPlayer player, ItemStack bundle) {
		// Checked explicitly: Inventory.add silently discards the item for a full creative inventory.
		if (player.getInventory().getFreeSlot() >= 0) {
			return player.getInventory().add(bundle);
		}
		
		return player.drop(bundle, false, Prediction.SERVER_ONLY) != null;
	}

	private static void message(ServerPlayer player, String key) {
		player.sendOverlayMessage(Component.translatable("message.macguffin." + key));
	}
}
