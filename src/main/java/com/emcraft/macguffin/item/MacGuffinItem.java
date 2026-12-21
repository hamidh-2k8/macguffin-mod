package com.emcraft.macguffin.item;

import com.emcraft.macguffin.server.MacGuffinSavedData;
import net.minecraft.network.chat.Component;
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
 * <p>Using it in the world duplicates it instead of throwing out its contents; the request is sent
 * by the client's {@code DupeRequests} and answered by the server's {@code DupeResponder}, so this
 * class holds no client code. Inventory-UI clicks keep vanilla bundle behavior. It also remembers
 * which player last held it, so it can be returned to them if it would otherwise be destroyed.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public class MacGuffinItem extends BundleItem {
	private static final Component STYLED_NAME = Component.translatable("item.macguffin.macguffin")
			.withStyle(style -> style.withColor(0xA52223));

	/**
	 * Creates the item.
	 *
	 * @param properties item properties, including the registry id
	 */
	public MacGuffinItem(Properties properties) {
		super(properties);
	}

	@Override
	public Component getName(ItemStack stack) {
		return STYLED_NAME;
	}

	/**
	 * Does nothing and never calls {@code super}, so vanilla's "hold to throw out contents" can't
	 * start. A dupe is requested through the client's use-item callback, which normally pre-empts this
	 * method; this only runs on the server (and as a safety net), where the request packet is what
	 * the server acts on.
	 *
	 * @param level the level of the user
	 * @param player the user
	 * @param hand the hand holding the item
	 * @return always {@code CONSUME} (no swing, no further use)
	 */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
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
			MacGuffinSavedData.get(level.getServer()).registerHandoff(
					level.getServer().overworld().getGameTime(),
					player.getUUID(),
					player.getName().getString()
			);
		}
	}
}
