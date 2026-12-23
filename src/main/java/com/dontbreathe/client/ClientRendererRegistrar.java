package com.dontbreathe.client;

import com.dontbreathe.DontBreatheMod;
import com.dontbreathe.entity.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = DontBreatheMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class ClientRendererRegistrar {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GODYONYSH.get(), ModEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.MULTI_ARMED.get(), ModEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.MULTI_ARMED_BRUTE.get(), ModEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.BLACK_EYED.get(), ModEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.COLOSSUS.get(), ModEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.CULTIST.get(), ModEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.BANDIT.get(), ModEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.CANNIBAL.get(), ModEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.HUNTER.get(), ModEntityRenderer::new);
    }
}
