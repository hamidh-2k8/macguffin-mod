package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes the MacGuffin drop on death even when {@code keepInventory} is on; every other item is
 * still kept. Anything holding a MacGuffin (a bundle or shulker box) drops whole.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(Player.class)
public abstract class PlayerMixin {

	/**
	 * Runs after vanilla's death drops. With {@code keepInventory} off vanilla already dropped
	 * everything, so this only acts when it is on.
	 *
	 * @param level the level the player died in
	 * @param ci the injection callback
	 */
	@Inject(method = "dropEquipment", at = @At("TAIL"))
	private void macguffin$dropMacGuffinDespiteKeepInventory(ServerLevel level, CallbackInfo ci) {
		if (!level.getGameRules().get(GameRules.KEEP_INVENTORY)) {
			return;
		}
		Player player = (Player) (Object) this;
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (!stack.isEmpty() && MacGuffinContents.isOrHoldsMacGuffin(stack)) {
				ItemEntity drop = player.createItemStackToDrop(stack, true, false);
				if (drop != null) {
					level.addFreshEntity(drop);
				}
				inventory.removeItemNoUpdate(i);
			}
		}
	}
}
