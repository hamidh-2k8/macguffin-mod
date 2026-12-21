package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import com.emcraft.macguffin.server.MacGuffinSavedData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Records a handoff when a player picks the MacGuffin up off the ground. */
@Mixin(LivingEntity.class)
public abstract class PlayerPickupMixin {

	@Inject(method = "onItemPickup", at = @At("HEAD"))
	private void macguffin$onItemPickup(ItemEntity entity, CallbackInfo ci) {
		if ((Object) this instanceof Player player
				&& !player.level().isClientSide()
				&& MacGuffinContents.isOrHoldsMacGuffin(entity.getItem())) {
			MinecraftServer server = player.level().getServer();
			MacGuffinSavedData.get(server).registerHandoff(
					server.overworld().getGameTime(),
					player.getUUID(),
					player.getName().getString()
			);
		}
	}

}
