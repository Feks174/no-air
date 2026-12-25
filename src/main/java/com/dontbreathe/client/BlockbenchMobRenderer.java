package com.dontbreathe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Monster;

public class BlockbenchMobRenderer<T extends Monster> extends LivingEntityRenderer<T, BlockbenchEntityModel<T>> {
    private final ResourceLocation texture;
    private final float scale;

    public BlockbenchMobRenderer(EntityRendererProvider.Context context, String modelName,
                                 ResourceLocation texture, float scale) {
        super(context, new BlockbenchEntityModel<>(BlockbenchModelLoader.load(modelName)), 0.5f);
        this.texture = texture;
        this.scale = scale;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(this.scale, this.scale, this.scale);
    }
}
