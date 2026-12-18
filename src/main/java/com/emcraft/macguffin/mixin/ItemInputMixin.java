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
 * Command item arguments (/give, /item replace ... with) can't create a MacGuffin.
 * The one authorized issuance builds its stack in code and never passes through here.
 */
@Mixin(ItemInput.class)
public abstract class ItemInputMixin {
	private static final SimpleCommandExceptionType macguffin$BLOCKED =
			new SimpleCommandExceptionType(Component.translatable("message.macguffin.command_blocked"));

	@Inject(method = "createItemStack", at = @At("HEAD"))
	private void macguffin$noCommandCreation(int count, CallbackInfoReturnable<ItemStack> cir) throws CommandSyntaxException {
		if (((ItemInput) (Object) this).item().value() == ModItems.MACGUFFIN) {
			throw macguffin$BLOCKED.create();
		}
	}
}
