package com.noslow.ripple;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;

public enum RippleParticleKind {
    FIREFLY(1.35,.14,.42,.76,.42,7,.8,2.1),
    LEAVES(1.55,.18,.4,.8,.48,6.3,.75,1.95),
    WEATHER(1.75,.16,.38,.72,.65,6.2,.9,2.4),
    FLAME(1.25,.14,.35,.72,.42,6.3,.8,1.9),
    RAIN(1.65,.34,.52,.48,2.8,7.5,1.1,3),
    SNOW(1.7,.28,.48,.58,1.85,6.4,1,2.4),
    BUBBLE(1.35,.22,.44,.84,1.35,4.2,.6,1.6),
    ASH(1.35,.16,.36,.86,1.05,2.8,.45,1.25),
    DUST(1.35,.18,.36,.84,1,3,.45,1.3),
    MAGICAL(1.6,.25,.46,.78,1.6,5.2,.75,2),
    PORTAL(1.7,.28,.48,.82,1.8,5.8,.85,2.2),
    CLOUD(1.6,.22,.44,.74,1.45,4.6,.65,1.85),
    EXPLOSION(1.55,.32,.52,.6,2.35,6.8,1,2.75),
    DEBRIS(1.55,.24,.44,.72,1.65,4.4,.7,1.9),
    BLOCK_BREAKING(1.15,.18,.38,.82,1.2,4,.55,1.6),
    CRIT(1.3,.2,.42,.78,1.45,5,.65,1.8);

    public final double radiusMultiplier, baseStrength, blend, drag, maxVelocity, speedScale, minSpeedFactor, maxSpeedFactor;

    RippleParticleKind(double a, double b, double c, double d, double e, double f, double g, double h) {
        radiusMultiplier = a; baseStrength = b; blend = c; drag = d;
        maxVelocity = e; speedScale = f; minSpeedFactor = g; maxSpeedFactor = h;
    }

    public static RippleParticleKind of(ParticleType<?> t) {
        if (t == ParticleTypes.CHERRY_LEAVES) return LEAVES;
        if (t == ParticleTypes.FLAME || t == ParticleTypes.SMALL_FLAME || t == ParticleTypes.SOUL_FIRE_FLAME) return FLAME;
        if (t == ParticleTypes.RAIN || t == ParticleTypes.SPLASH || t == ParticleTypes.FISHING) return RAIN;
        if (t == ParticleTypes.SNOWFLAKE) return SNOW;
        if (t == ParticleTypes.BUBBLE || t == ParticleTypes.BUBBLE_POP || t == ParticleTypes.BUBBLE_COLUMN_UP || t == ParticleTypes.CURRENT_DOWN) return BUBBLE;
        if (t == ParticleTypes.ASH || t == ParticleTypes.WHITE_ASH) return ASH;
        if (t == ParticleTypes.DUST || t == ParticleTypes.DUST_COLOR_TRANSITION || t == ParticleTypes.FALLING_DUST) return DUST;
        if (t == ParticleTypes.ENCHANT || t == ParticleTypes.EFFECT || t == ParticleTypes.ENTITY_EFFECT || t == ParticleTypes.INSTANT_EFFECT || t == ParticleTypes.WITCH || t == ParticleTypes.END_ROD || t == ParticleTypes.TOTEM_OF_UNDYING) return MAGICAL;
        if (t == ParticleTypes.PORTAL || t == ParticleTypes.REVERSE_PORTAL || t == ParticleTypes.DRAGON_BREATH) return PORTAL;
        if (t == ParticleTypes.CLOUD || t == ParticleTypes.SMOKE || t == ParticleTypes.LARGE_SMOKE || t == ParticleTypes.WHITE_SMOKE || t == ParticleTypes.POOF || t == ParticleTypes.CAMPFIRE_COSY_SMOKE || t == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE) return CLOUD;
        if (t == ParticleTypes.EXPLOSION || t == ParticleTypes.FIREWORK || t == ParticleTypes.FLASH) return EXPLOSION;
        if (t == ParticleTypes.ITEM || t == ParticleTypes.ITEM_SLIME || t == ParticleTypes.ITEM_SNOWBALL || t == ParticleTypes.LAVA) return DEBRIS;
        if (t == ParticleTypes.BLOCK) return BLOCK_BREAKING;
        if (t == ParticleTypes.CRIT || t == ParticleTypes.ENCHANTED_HIT) return CRIT;
        return null;
    }
}
