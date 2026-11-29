package com.heliosphere.core.perf.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Server lag: dropped items of the same kind merge from 1.25 blocks apart instead of 0.5, so piles become a few stacks. */
@Mixin(ItemEntity.class)
public abstract class ItemMergeMixin {
    @ModifyConstant(method = "mergeWithNeighbours", constant = @Constant(doubleValue = 0.5))
    private double heliosphere$reach(double d) { return 1.25; }
}
