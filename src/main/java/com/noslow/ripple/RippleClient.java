package com.noslow.ripple;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "ripple", dist = Dist.CLIENT)
public final class RippleClient {
    private static final KeyMapping OPEN = new KeyMapping("key.ripple.open_config",
            InputConstants.Type.KEYSYM, 66, "key.categories.ripple");

    public RippleClient(IEventBus modBus, ModContainer container) {
        RippleConfig.load();
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(OPEN));
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (IConfigScreenFactory) (c, parent) -> new RippleConfigScreen(parent));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            RippleEntityTracker.tick(mc);
            while (OPEN.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new RippleConfigScreen(null));
            }
        });
    }
}
