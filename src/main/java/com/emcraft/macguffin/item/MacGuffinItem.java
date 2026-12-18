package com.emcraft.macguffin.item;

import net.minecraft.world.item.BundleItem;

/**
 * The singleton MacGuffin: a bundle with vanilla storage behavior.
 * Duplication on use is added in Phase B; for now it behaves like a normal bundle.
 * 
 * @author Austin
 * @version 1.0	
 */
public class MacGuffinItem extends BundleItem {
	
	public MacGuffinItem(Properties properties) {
		super(properties);
	}
}
