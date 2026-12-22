package com.noslow.ripple;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class RippleParticleBehavior {
    public static void tick(Particle particle) {
        RippleParticleAccess p = (RippleParticleAccess) particle;
        RippleParticleKind kind = p.ripple$getKind();
        if (kind == null && particle instanceof TerrainParticle) kind = RippleParticleKind.BLOCK_BREAKING;
        if (kind == null) return;
        RippleConfig c = RippleConfig.current;
        if (!particle.isAlive() || !c.enabled()
                || (kind == RippleParticleKind.BLOCK_BREAKING && !c.blockBreaking())
                || (kind == RippleParticleKind.CRIT && !c.crit())) {
            p.ripple$clear();
            return;
        }
        double radius = c.radius() * kind.radiusMultiplier;
        double strength = c.strength() * kind.baseStrength;
        Vec3 total = Vec3.ZERO;
        for (RippleEntityTracker.Sample s : RippleEntityTracker.samples) {
            total = total.add(impulse(kind, p.ripple$getPosition(), p.ripple$getAge(), radius, strength, s));
        }
        if (total.lengthSqr() > 1.0E-6) {
            p.ripple$push(total, kind.blend, kind.maxVelocity * Math.max(1.3, c.strength() * 1.15));
        }
        p.ripple$settle(kind.drag);
    }

    private static Vec3 impulse(RippleParticleKind kind, Vec3 pos, int age, double radius, double strength,
                                RippleEntityTracker.Sample s) {
        double reach = radius + s.radius() * 1.45;
        Vec3 offset = pos.subtract(s.center());
        double distSqr = offset.lengthSqr();
        double speed = s.movement().length();
        if (distSqr > reach * reach || speed <= 1.0E-4) return Vec3.ZERO;
        double fall = smoothStep(1 - Math.sqrt(distSqr) / reach);
        fall *= .72 + fall * .9;
        Vec3 move = s.movement().scale(1 / speed);
        Vec3 noise = noise(pos, age);
        Vec3 radial = normalize(offset, noise);
        Vec3 away = horizontal(radial, move, noise);
        Vec3 forward = horizontal(move, away, noise);
        Vec3 side = new Vec3(-away.z, 0, away.x);
        if (side.lengthSqr() < 1.0E-6) side = new Vec3(-forward.z, 0, forward.x);
        double sign = Math.signum(forward.x * away.z - forward.z * away.x);
        if (sign == 0) sign = Math.sin(pos.x * 3.7 + pos.z * 5.1 + age * .23) >= 0 ? 1 : -1;
        side = normalize(side.scale(sign), noise);
        Vec3 dir = switch (kind) {
            case FIREFLY -> normalize(radial.scale(.88).add(forward.scale(-.2)).add(side.scale(.38)).add(0,.35,0).add(noise.scale(.28)), radial);
            case LEAVES -> normalize(away.scale(.55).add(forward.scale(-.12)).add(side.scale(1.1)).add(0,.32,0).add(flatten(noise).scale(.35)), away);
            case RAIN -> normalize(away.scale(1.55).add(0,1.85,0).add(side.scale(.22)).add(noise.scale(.12)), away);
            case SNOW -> normalize(away.scale(1.05).add(side.scale(1.5)).add(0,.38,0).add(noise.scale(.18)), away);
            case BUBBLE -> normalize(away.scale(.62).add(side.scale(.55)).add(0,1.25,0).add(noise.scale(.14)), away);
            case ASH, DUST -> normalize(away.scale(.78).add(side.scale(.45)).add(0,.58,0).add(noise.scale(.2)), away);
            case MAGICAL -> normalize(away.scale(.68).add(side.scale(1.35)).add(0,.85,0).add(noise.scale(.32)), away);
            case PORTAL -> normalize(side.scale(1.55).add(radial.scale(.42)).add(forward.scale(-.15)).add(0,.46,0).add(noise.scale(.22)), side);
            case CLOUD -> normalize(away.scale(.95).add(side.scale(.55)).add(0,.55,0).add(noise.scale(.22)), away);
            case EXPLOSION -> normalize(radial.scale(1.35).add(side.scale(.28)).add(0,.35,0).add(noise.scale(.16)), radial);
            case DEBRIS -> normalize(away.scale(1.1).add(side.scale(.25)).add(0,.72,0).add(noise.scale(.16)), away);
            case WEATHER -> normalize(away.scale(1.35).add(0,.75,0).add(forward.scale(-.06)).add(side.scale(.42)).add(noise.scale(.12)), away);
            case FLAME -> normalize(away.scale(.88).add(forward.scale(-.1)).add(side.scale(.45)).add(0,.58,0).add(noise.scale(.16)), away);
            case BLOCK_BREAKING -> normalize(away.scale(.72).add(forward.scale(-.08)).add(side.scale(.32)).add(0,.42,0).add(noise.scale(.2)), away);
            case CRIT -> normalize(radial.scale(.95).add(side.scale(.55)).add(0,.65,0).add(noise.scale(.24)), radial);
        };
        double factor = Mth.clamp(speed * kind.speedScale, kind.minSpeedFactor, kind.maxSpeedFactor);
        return dir.scale(strength * fall * factor * (1.1 + s.radius() * .35));
    }

    private static Vec3 noise(Vec3 p, int age) {
        double a = p.x * 7.13 + p.y * 5.17 + p.z * 3.91 + age * .19;
        return normalize(new Vec3(
                Math.sin(a) * .65 + Math.cos(a * .77) * .35,
                Math.cos(a * 1.11) * .55,
                Math.sin(a * .83 + 1.4) * .65 + Math.cos(a * .51) * .35), new Vec3(1, 0, 0));
    }

    private static Vec3 flatten(Vec3 v) { return new Vec3(v.x, 0, v.z); }

    private static Vec3 horizontal(Vec3 a, Vec3 b, Vec3 c) {
        for (Vec3 v : new Vec3[]{a, b, c}) {
            Vec3 f = flatten(v);
            if (f.lengthSqr() > 1.0E-6) return f.normalize();
        }
        return new Vec3(1, 0, 0);
    }

    private static Vec3 normalize(Vec3 v, Vec3 fallback) {
        if (v.lengthSqr() > 1.0E-6) return v.normalize();
        return fallback.lengthSqr() > 1.0E-6 ? fallback.normalize() : new Vec3(1, 0, 0);
    }

    private static double smoothStep(double v) {
        double t = Mth.clamp(v, 0, 1);
        return t * t * (3 - 2 * t);
    }
}
