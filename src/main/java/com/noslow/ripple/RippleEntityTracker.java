package com.noslow.ripple;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RippleEntityTracker {
    public record Sample(Vec3 center, Vec3 movement, double radius) {}

    static List<Sample> samples = List.of();

    static void tick(Minecraft mc) {
        Entity camera = mc.getCameraEntity() != null ? mc.getCameraEntity() : mc.player;
        if (mc.level == null || camera == null) { samples = List.of(); return; }
        double range = Math.max(10, RippleConfig.current.radius() * 6);
        AABB box = new AABB(camera.position(), camera.position()).inflate(range);
        List<Sample> out = new ArrayList<>();
        add(out, mc.player);
        for (Entity e : mc.level.getEntities(mc.player, box, x -> true)) add(out, e);
        samples = List.copyOf(out);
    }

    private static void add(List<Sample> out, Entity e) {
        if (e == null || !e.isAlive() || e.isSpectator()) return;
        Vec3 move = e.position().subtract(e.xOld, e.yOld, e.zOld);
        if (move.lengthSqr() < 1.0E-5) move = e.getDeltaMovement();
        if (move.lengthSqr() < 1.0E-5) return;
        out.add(new Sample(e.position().add(0, e.getBbHeight() * .5, 0), move,
                Math.max(e.getBbWidth() * .6, .35)));
    }
}
