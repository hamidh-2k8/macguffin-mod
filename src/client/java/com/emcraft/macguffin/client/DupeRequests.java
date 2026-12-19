package com.emcraft.macguffin.client;

import com.emcraft.macguffin.item.MacGuffinItem;
import com.emcraft.macguffin.item.Timestamp;
import com.emcraft.macguffin.network.DupeRequestPayload;
import com.emcraft.macguffin.network.DupeResultPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;

/**
 * Client side of the dupe: sends the request when the MacGuffin is used and shows the server's
 * answer. Static; call {@link #register()} once at client startup. It decides nothing: the server
 * checks everything and the client only displays the outcome.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class DupeRequests {
	private DupeRequests() {
	}

	/** Hooks the item's use action to {@link #send(InteractionHand)} and starts listening for results. */
	public static void register() {
		MacGuffinItem.clientUseHook = DupeRequests::send;
		ClientPlayNetworking.registerGlobalReceiver(DupeResultPayload.TYPE,
				(payload, context) -> show(context.client(), payload));
	}

	/**
	 * Asks the server to duplicate the MacGuffin held in the given hand.
	 *
	 * @param hand the hand that used the item
	 */
	public static void send(InteractionHand hand) {
		ClientPlayNetworking.send(new DupeRequestPayload(hand == InteractionHand.OFF_HAND));
	}

	private static void show(Minecraft client, DupeResultPayload result) {
		Component message = switch (result.outcome()) {
			case SUCCESS -> Component.translatable("message.macguffin.success");
			case COOLDOWN -> Component.translatable("message.macguffin.cooldown",
					new Timestamp(result.remainingTicks()).format());
			case FAILED -> Component.translatable("message.macguffin.failed");
		};
		client.gui.hud.setOverlayMessage(message, false);
		if (client.player != null) {
			SoundEvent sound = result.outcome() == DupeResultPayload.Outcome.SUCCESS
					? SoundEvents.BUNDLE_INSERT : SoundEvents.BUNDLE_INSERT_FAIL;
			client.player.playSound(sound, 1.0F, 1.0F);
		}
	}
}
