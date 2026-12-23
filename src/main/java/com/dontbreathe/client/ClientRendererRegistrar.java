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
        // Godyonysh: skull head on long neck, oval body, stilt legs, spear arms (+1 block height)
        event.registerEntityRenderer(ModEntities.GODYONYSH.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard().arms(2).skull().legLength(24).armLength(20)
                        .limbWidth(2).bodyWidth(6).neck(6).extraLegs(1).ovalBody(),
                texture("godyonysh"), 1.33f));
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
        // Colossus: giant (+3 blocks height)
        event.registerEntityRenderer(ModEntities.COLOSSUS.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), texture("colossus"), 4.5f));
        // Human factions with hoods and weapons per references
        event.registerEntityRenderer(ModEntities.CULTIST.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard().hood(), texture("cultist"), 1.5f));
        event.registerEntityRenderer(ModEntities.BANDIT.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard().hood(), texture("bandit"), 1.5f));
        event.registerEntityRenderer(ModEntities.CANNIBAL.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), texture("cannibal"), 1.5f));
        event.registerEntityRenderer(ModEntities.HUNTER.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard().weapon(), texture("hunter"), 1.5f));
    }
}
