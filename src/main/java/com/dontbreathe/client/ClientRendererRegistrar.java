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
        // Godyonysh: quadruped cow-based model with pale recolored texture
        event.registerEntityRenderer(ModEntities.GODYONYSH.get(), ctx -> new ModCowRenderer<>(ctx,
                texture("godyonysh_cow"), 1.5f));
        // Multi-Armed: oval dark body with many long thin arms
        event.registerEntityRenderer(ModEntities.MULTI_ARMED.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard().arms(2).legLength(14).armLength(18)
                        .limbWidth(2).bodyWidth(6).ovalBody().singleEye(),
                texture("multi_armed"), 1.5f));
        event.registerEntityRenderer(ModEntities.MULTI_ARMED_BRUTE.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard().arms(2).legLength(14).armLength(18)
                        .limbWidth(2).bodyWidth(6).ovalBody().singleEye(),
                texture("multi_armed_brute"), 2.0f));
        // Black-Eyed Stalker: hypnotic gaze
        event.registerEntityRenderer(ModEntities.BLACK_EYED.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard().armLength(18).limbWidth(2).bodyWidth(6),
                texture("black_eyed_stalker"), 1.6f));
        // Colossus: alternate massive long-armed silhouette
        event.registerEntityRenderer(ModEntities.COLOSSUS.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard().armLength(20).limbWidth(6).bodyWidth(12).legLength(16).ovalBody(),
                texture("colossus"), 4.0f));
        // Human factions at player height or half a block taller
        event.registerEntityRenderer(ModEntities.CULTIST.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard().hood(), texture("cultist"), 1.25f));
        event.registerEntityRenderer(ModEntities.BANDIT.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard().hood(), texture("bandit"), 1.25f));
        event.registerEntityRenderer(ModEntities.CANNIBAL.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), texture("cannibal"), 1.25f));
        event.registerEntityRenderer(ModEntities.HUNTER.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard().weapon(), texture("hunter"), 1.25f));
    }
}
