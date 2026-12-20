package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.ModItems;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Command item arguments ({@code /give}, {@code /item replace ... with}) can't create a MacGuffin.
 * The one authorized issuance builds its stack in code and never passes through here. Commands
 * that copy an existing stack or parse item data from NBT are not covered.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(ItemInput.class)
public abstract class ItemInputMixin {
	private static final SimpleCommandExceptionType macguffin$BLOCKED = new SimpleCommandExceptionType(Component.translatable("message.macguffin.command_blocked"));

	/**
	 * Fails the command when the argument names the MacGuffin.
	 *
	 * @param count the requested stack size
	 * @param cir the callback
	 * @throws CommandSyntaxException always, when the item is the MacGuffin
	 */
	@Inject(method = "createItemStack", at = @At("HEAD"))
	private void macguffin$noCommandCreation(int count, CallbackInfoReturnable<ItemStack> cir) throws CommandSyntaxException {
		if (((ItemInput) (Object) this).item().value() == ModItems.MACGUFFIN) {
			throw macguffin$BLOCKED.create();
		}
	}
}
