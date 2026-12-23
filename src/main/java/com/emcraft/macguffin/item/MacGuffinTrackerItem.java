package com.emcraft.macguffin.item;

import com.emcraft.macguffin.server.MacGuffinSavedData;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * A compass that points to the MacGuffin: at the holder while one is online and carrying it, at the
 * stash container while it is stashed, and spins otherwise.
 *
 * <p>It works through the vanilla {@code LODESTONE_TRACKER} component with {@code tracked = false},
 * so the vanilla compass item model draws the needle and vanilla never clears the target for lack of
 * a lodestone. The target is refreshed once a second on the server.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public class MacGuffinTrackerItem extends Item {
	private static final int UPDATE_INTERVAL = 20;
	private static final Component STYLED_NAME = Component.translatable("item.macguffin.macguffin_tracker")
			.withStyle(style -> style.withColor(0xA52223));

	/**
	 * Creates the item.
	 *
	 * @param properties item properties, including the registry id
	 */
	public MacGuffinTrackerItem(Properties properties) {
		super(properties);
	}

	@Override
	public Component getName(ItemStack stack) {
		return STYLED_NAME;
	}

	/**
	 * Cancels vanilla's re-equip animation (the hand dipping down and back up) when only the needle
	 * target changed, so a tracker held while its target moves doesn't bob every second. Switching to
	 * or from the tracker still animates normally. Fabric API hook; called on the client.
	 */
	@Override
	public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack,
			ItemStack newStack) {
		return false;
	}

	/**
	 * Points the needle at the MacGuffin's current location, once a second. The stack is only
	 * changed when the target moves, so a still target causes no inventory updates.
	 */
	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		super.inventoryTick(stack, level, owner, slot);
		if (level.getGameTime() % UPDATE_INTERVAL != 0) {
			return;
		}
		LodestoneTracker tracker = new LodestoneTracker(findTarget(level.getServer()), false);
		if (!tracker.equals(stack.get(DataComponents.LODESTONE_TRACKER))) {
			stack.set(DataComponents.LODESTONE_TRACKER, tracker);
		}
	}

	private static Optional<GlobalPos> findTarget(MinecraftServer server) {
		MacGuffinSavedData data = MacGuffinSavedData.get(server);
		if (data.isStashed()) {
			Optional<Vec3i> pos = data.getStashLocation();
			Optional<ResourceKey<Level>> dimension = data.getStashDimension()
					.map(Identifier::tryParse)
					.map(id -> ResourceKey.create(Registries.DIMENSION, id));
			if (pos.isPresent() && dimension.isPresent()) {
				return Optional.of(GlobalPos.of(dimension.get(), new BlockPos(pos.get().getX(), pos.get().getY(), pos.get().getZ())));
			}
			return Optional.empty();
		}
		return data.getHolderPlayer(server)
				.map(holder -> GlobalPos.of(holder.level().dimension(), holder.blockPosition()));
	}
}
