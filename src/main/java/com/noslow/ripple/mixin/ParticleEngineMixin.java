package com.noslow.ripple.mixin;

import com.noslow.ripple.*;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("RETURN"))
    private void ripple$tag(ParticleOptions options, double x, double y, double z,
                            double dx, double dy, double dz, CallbackInfoReturnable<Particle> cir) {
        Particle p = cir.getReturnValue();
        if (p != null) ((RippleParticleAccess) p).ripple$setKind(RippleParticleKind.of(options.getType()));
    }

    @Inject(method = "tickParticle", at = @At("TAIL"))
    private void ripple$displace(Particle particle, CallbackInfo ci) {
        RippleParticleBehavior.tick(particle);
    }
}
