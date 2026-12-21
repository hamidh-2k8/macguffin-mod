package com.emcraft.macguffin.mixin;

import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the two halves of a double chest's container, so a stash can be pinned to one block. */
@Mixin(CompoundContainer.class)
public interface CompoundContainerAccessor {
	@Accessor("container1")
	Container macguffin$getContainer1();

	@Accessor("container2")
	Container macguffin$getContainer2();
}
