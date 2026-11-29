package com.heliosphere.core.perf.mixin;

import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ExperienceOrb.class)
public interface ExperienceOrbAccess {
    @Accessor("count") int heliosphere$count();
    @Accessor("count") void heliosphere$setCount(int count);
    @Invoker("setValue") void heliosphere$setValue(int value);
}
