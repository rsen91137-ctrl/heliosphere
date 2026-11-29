package com.heliosphere.core.perf.mixin;

import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Server lag: experience orbs only merged with orbs of the same value, so farms and battles left hundreds of them
 * (5 000 in one End farm of a real save), each moving and colliding every tick. Once a second an orb now takes in every
 * orb within 2 blocks, whatever their value: one orb carries the whole sum, nothing is lost.
 */
@Mixin(ExperienceOrb.class)
public abstract class OrbClumpMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void heliosphere$clump(CallbackInfo ci) {
        ExperienceOrb self = (ExperienceOrb) (Object) this;
        if (self.level().isClientSide() || self.isRemoved() || (self.tickCount + self.getId()) % 20 != 0) return;
        var near = self.level().getEntitiesOfClass(ExperienceOrb.class, self.getBoundingBox().inflate(2.0), o -> o != self && o.isAlive());
        if (near.isEmpty()) return;
        long total = (long) self.getValue() * ((ExperienceOrbAccess) self).heliosphere$count();
        for (ExperienceOrb o : near) {
            total += (long) o.getValue() * ((ExperienceOrbAccess) o).heliosphere$count();
            o.discard();
            if (total > 1_000_000) break;
        }
        ((ExperienceOrbAccess) self).heliosphere$setCount(1);
        ((ExperienceOrbAccess) self).heliosphere$setValue((int) Math.min(Integer.MAX_VALUE, total));
    }
}
