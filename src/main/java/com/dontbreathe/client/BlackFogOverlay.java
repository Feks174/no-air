package com.dontbreathe.client;

import com.dontbreathe.DontBreatheMod;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = DontBreatheMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public class BlackFogOverlay {
    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (isInBlackSmoke()) {
            event.setRed(0.02f);
            event.setGreen(0.02f);
            event.setBlue(0.03f);
        }
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (isInBlackSmoke()) {
            event.setNearPlaneDistance(0.5f);
            event.setFarPlaneDistance(8.0f);
        }
    }

    private static boolean isInBlackSmoke() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return false;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof AreaEffectCloud cloud && isOurSmoke(cloud)) {
                double dx = mc.player.getX() - cloud.getX();
                double dz = mc.player.getZ() - cloud.getZ();
                double dy = mc.player.getY() - cloud.getY();
                if (dx * dx + dz * dz <= cloud.getRadius() * cloud.getRadius() && dy >= -3.0 && dy <= 6.0) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isOurSmoke(AreaEffectCloud cloud) {
        return cloud.getParticle() instanceof ColorParticleOption
                || cloud.getParticle() == ParticleTypes.LARGE_SMOKE;
    }
}
