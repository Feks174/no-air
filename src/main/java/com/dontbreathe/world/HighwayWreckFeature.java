package com.dontbreathe.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class HighwayWreckFeature extends Feature<NoneFeatureConfiguration> {
    public HighwayWreckFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();

        // A stretch of road with wrecked cars along it
        for (int i = -12; i <= 12; i++) {
            BlockPos roadPos = level.getHeightmapPos(
                    net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG,
                    origin.offset(i, 0, 0));
            level.setBlock(roadPos.below(), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);

            if (i % 4 == 0) {
                buildWreckedCar(level, roadPos.offset(0, 0, 2), i);
            }
        }
        return true;
    }

    private void buildWreckedCar(WorldGenLevel level, BlockPos pos, int seed) {
        // Simple 2x1x4 car body from concrete + glass, sometimes a loot chest in the trunk
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = 0; dz <= 3; dz++) {
                level.setBlock(pos.offset(dx, 0, dz), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
                if (dz == 1 || dz == 2) {
                    level.setBlock(pos.offset(dx, 1, dz), Blocks.GLASS.defaultBlockState(), 2);
                }
            }
        }
        level.setBlock(pos.offset(0, 1, 0), Blocks.AIR.defaultBlockState(), 2);

        if (seed % 8 == 0) {
            BlockPos chestPos = pos.offset(0, 0, 4);
            level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
            if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
                LocationLoot.fillUsefulChest(chest, seed);
            }
        }
    }
}
