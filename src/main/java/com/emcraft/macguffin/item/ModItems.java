package com.emcraft.macguffin.item;

import com.emcraft.macguffin.Macguffin;
import java.util.Optional;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.LodestoneTracker;

/**
 * Item registration. Registering the item does not create any instance, and the item is
 * intentionally not added to any creative tab or recipe.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class ModItems {
	/** Registry key of the MacGuffin item ({@code macguffin:macguffin}). */
	public static final ResourceKey<Item> MACGUFFIN_KEY =
			ResourceKey.create(Registries.ITEM, Macguffin.id("macguffin"));

	/**
	 * The registered MacGuffin item type. It has stack size 1, vanilla bundle storage and a
	 * permanent enchantment glint. It is deliberately <em>not</em> fire resistant: fire and lava
	 * damage must reach {@link MacGuffinProtection} so the item is returned to its holder.
	 */
	public static final Item MACGUFFIN = Registry.register(
			BuiltInRegistries.ITEM,
			MACGUFFIN_KEY,
			new MacGuffinItem(new Item.Properties()
					.setId(MACGUFFIN_KEY)
					.stacksTo(1)
					.component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)
					.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
					.component(DataComponents.TOOLTIP_STYLE, Macguffin.id("macguffin"))));

	/** Registry key of the tracker compass ({@code macguffin:macguffin_tracker}). */
	public static final ResourceKey<Item> MACGUFFIN_TRACKER_KEY =
			ResourceKey.create(Registries.ITEM, Macguffin.id("macguffin_tracker"));

	/**
	 * A craftable compass that points to the MacGuffin. It starts with an empty, untracked lodestone
	 * target so a freshly crafted one spins instead of pointing at spawn.
	 */
	public static final Item MACGUFFIN_TRACKER = Registry.register(
			BuiltInRegistries.ITEM,
			MACGUFFIN_TRACKER_KEY,
			new MacGuffinTrackerItem(new Item.Properties()
					.setId(MACGUFFIN_TRACKER_KEY)
					.stacksTo(1)
					.component(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.empty(), false))
					.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
					.component(DataComponents.TOOLTIP_STYLE, Macguffin.id("macguffin"))));

	private ModItems() {
	}

	/** Forces class loading so the items are registered during mod initialization. */
	public static void register() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(output -> output.accept(MACGUFFIN_TRACKER));
	}
}
