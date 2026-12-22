package com.noslow.ripple.mixin;

import com.noslow.ripple.*;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;

@Mixin(Particle.class)
public abstract class ParticleMixin implements RippleParticleAccess {
    @Shadow protected double x;
    @Shadow protected double y;
    @Shadow protected double z;
    @Shadow protected int age;
    @Shadow protected boolean removed;
    @Shadow public abstract void move(double dx, double dy, double dz);

    @Unique private Vec3 ripple$velocity = Vec3.ZERO;
    @Unique private RippleParticleKind ripple$kind;

    public RippleParticleKind ripple$getKind() { return ripple$kind; }
    public void ripple$setKind(RippleParticleKind kind) { ripple$kind = kind; }
    public Vec3 ripple$getPosition() { return new Vec3(x, y, z); }
    public int ripple$getAge() { return age; }
    public void ripple$clear() { ripple$velocity = Vec3.ZERO; }

    public void ripple$push(Vec3 impulse, double blend, double max) {
        if (impulse.lengthSqr() < 1.0E-6) return;
        Vec3 v = ripple$velocity.scale(1 - blend).add(impulse.scale(blend));
        ripple$velocity = v.lengthSqr() > max * max ? v.normalize().scale(max) : v;
    }

    public void ripple$settle(double drag) {
        if (removed || ripple$velocity.lengthSqr() < 1.0E-6) { ripple$clear(); return; }
        move(ripple$velocity.x, ripple$velocity.y, ripple$velocity.z);
        ripple$velocity = ripple$velocity.scale(drag);
        if (ripple$velocity.lengthSqr() < 1.0E-6) ripple$clear();
    }
}
