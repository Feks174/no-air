package com.dontbreathe.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class GraveyardFeature extends Feature<NoneFeatureConfiguration> {
    public GraveyardFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();

        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                BlockPos ground = level.getHeightmapPos(
                        net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG,
                        origin.offset(dx, 0, dz));

                if (dx % 3 == 0 && dz % 3 == 0) {
                    level.setBlock(ground.below(), Blocks.COARSE_DIRT.defaultBlockState(), 2);
                    level.setBlock(ground, Blocks.OAK_FENCE.defaultBlockState(), 2);

                    if (Math.abs(dx * dz) % 5 == 0) {
                        BlockPos chestPos = ground.below().offset(1, 0, 0);
                        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
                        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
                            chest.setLootTable(BuiltInLootTables.ABANDONED_MINESHAFT);
                            chest.setLootTableSeed(level.getSeed() + dx * 31 + dz);
                        }
                    }
                }
            }
        }
        return true;
    }
}
