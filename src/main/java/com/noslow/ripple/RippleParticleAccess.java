package com.noslow.ripple;

import net.minecraft.world.phys.Vec3;

public interface RippleParticleAccess {
    RippleParticleKind ripple$getKind();
    void ripple$setKind(RippleParticleKind kind);
    Vec3 ripple$getPosition();
    int ripple$getAge();
    void ripple$push(Vec3 impulse, double blend, double max);
    void ripple$settle(double drag);
    void ripple$clear();
}
