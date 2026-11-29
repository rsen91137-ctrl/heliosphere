package com.heliosphere.planets.tech.perf;

import com.heliosphere.planets.tech.TechMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Server lag: a machine closing on its target asked for a new path every tick. Against a player in a sealed base or
 * deep underground no path exists, so every one of those searches ran to the pathfinder's node limit: a handful of
 * machines took two thirds of the server's tick (measured on a real save). Now a machine re-plans twice a second while
 * it has a way to its target, and when it has none it tries again after 1, 1.5, 2 ... up to 3.5 seconds (staggered by
 * entity id so a siege does not plan all at once); meanwhile it keeps walking whatever path it has, and digging takes
 * over when it is stuck (Underground).
 */
@Mixin(TechMob.class)
public abstract class TechPathMixin {
    @Unique private int heliosphere$nextPlan;
    @Unique private int heliosphere$misses;

    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;moveTo(Lnet/minecraft/world/entity/Entity;D)Z"))
    private boolean heliosphere$plan(PathNavigation nav, Entity target, double speed) {
        TechMob self = (TechMob) (Object) this;
        int now = self.tickCount;
        if (now < heliosphere$nextPlan) return !nav.isDone();
        boolean ok = nav.moveTo(target, speed);
        Path p = nav.getPath();
        boolean reaches = ok && p != null && p.canReach();
        heliosphere$misses = reaches ? 0 : Math.min(heliosphere$misses + 1, 6);
        heliosphere$nextPlan = now + (reaches ? 10 : 10 + 10 * heliosphere$misses) + (self.getId() & 7);
        return ok;
    }
}
