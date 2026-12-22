package com.noslow.ripple;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.util.Mth;
import net.neoforged.fml.loading.FMLPaths;

public record RippleConfig(double radius, double strength, boolean enabled, boolean blockBreaking, boolean crit) {
    public static final RippleConfig DEFAULTS = new RippleConfig(1.15, 1.85, true, false, false);
    public static RippleConfig current = DEFAULTS;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path() { return FMLPaths.CONFIGDIR.get().resolve("ripple.json"); }

    private RippleConfig sanitized() {
        return new RippleConfig(step(Mth.clamp(radius, .75, 16)), step(Mth.clamp(strength, .25, 10)),
                enabled, blockBreaking, crit);
    }

    private static double step(double v) { return Math.round(v / .05) * .05; }

    static void load() {
        if (!Files.exists(path())) return;
        try {
            RippleConfig c = GSON.fromJson(Files.readString(path()), RippleConfig.class);
            if (c != null) current = c.sanitized();
        } catch (Exception e) {
            current = DEFAULTS;
        }
    }

    public static void save(RippleConfig config) {
        current = config.sanitized();
        try {
            Files.writeString(path(), GSON.toJson(current));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
