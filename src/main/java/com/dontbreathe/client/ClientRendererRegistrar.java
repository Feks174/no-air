package com.dontbreathe.client;

import com.dontbreathe.DontBreatheMod;
import com.dontbreathe.entity.ModEntities;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = DontBreatheMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class ClientRendererRegistrar {
    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(DontBreatheMod.MOD_ID, "textures/entity/" + name + ".png");
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // Godyonysh: reference skull-headed stilt creature
        event.registerEntityRenderer(ModEntities.GODYONYSH.get(), ctx -> new BlockbenchMobRenderer<>(ctx,
                "godyonysh", texture("godyonysh"), 1.2f));

        // Detailed Blockbench JSON models
        event.registerEntityRenderer(ModEntities.MULTI_ARMED.get(), ctx -> new BlockbenchMobRenderer<>(ctx,
                "multi_armed", texture("multi_armed"), 1.5f));
        event.registerEntityRenderer(ModEntities.MULTI_ARMED_BRUTE.get(), ctx -> new BlockbenchMobRenderer<>(ctx,
                "multi_armed_brute", texture("multi_armed_brute"), 2.0f));
        event.registerEntityRenderer(ModEntities.BLACK_EYED.get(), ctx -> new BlockbenchMobRenderer<>(ctx,
                "black_eyed_stalker", texture("black_eyed_stalker"), 1.6f));
        event.registerEntityRenderer(ModEntities.COLOSSUS.get(), ctx -> new BlockbenchMobRenderer<>(ctx,
                "colossus", texture("colossus"), 4.0f));
        event.registerEntityRenderer(ModEntities.CULTIST.get(), ctx -> new BlockbenchMobRenderer<>(ctx,
                "cultist", texture("cultist"), 1.25f));
        event.registerEntityRenderer(ModEntities.BANDIT.get(), ctx -> new BlockbenchMobRenderer<>(ctx,
                "bandit", texture("bandit"), 1.25f));
        event.registerEntityRenderer(ModEntities.CANNIBAL.get(), ctx -> new BlockbenchMobRenderer<>(ctx,
                "cannibal", texture("cannibal"), 1.25f));
        event.registerEntityRenderer(ModEntities.HUNTER.get(), ctx -> new BlockbenchMobRenderer<>(ctx,
                "hunter", texture("hunter"), 1.25f));
    }
}
