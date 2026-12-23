package com.dontbreathe.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class SettlementFeature extends Feature<NoneFeatureConfiguration> {
    public SettlementFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();

        // A small settlement: 3-4 simple ruined houses around a central well
        buildHouse(level, origin.offset(-6, 0, -6), 11);
        buildHouse(level, origin.offset(6, 0, -6), 23);
        buildHouse(level, origin.offset(-6, 0, 6), 37);
        buildHouse(level, origin.offset(6, 0, 6), 51);

        // Central well
        BlockPos well = level.getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, origin);
        level.setBlock(well, Blocks.COBBLESTONE.defaultBlockState(), 2);
        level.setBlock(well.above(), Blocks.OAK_FENCE.defaultBlockState(), 2);

        return true;
    }

    private void buildHouse(WorldGenLevel level, BlockPos pos, int seed) {
        BlockPos ground = level.getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, pos);
        int size = 5;
        // Walls of cobblestone, some broken
        for (int dx = 0; dx < size; dx++) {
            for (int dz = 0; dz < size; dz++) {
                boolean edge = dx == 0 || dx == size - 1 || dz == 0 || dz == size - 1;
                if (!edge) continue;
                if ((dx * 7 + dz * 13 + seed) % 5 == 0) continue; // broken wall sections
                level.setBlock(ground.offset(dx, 0, dz), Blocks.COBBLESTONE.defaultBlockState(), 2);
                level.setBlock(ground.offset(dx, 1, dz), Blocks.COBBLESTONE.defaultBlockState(), 2);
                if ((dx + dz + seed) % 3 != 0) {
                    level.setBlock(ground.offset(dx, 2, dz), Blocks.OAK_PLANKS.defaultBlockState(), 2);
                }
            }
        }
        // Floor
        for (int dx = 1; dx < size - 1; dx++) {
            for (int dz = 1; dz < size - 1; dz++) {
                level.setBlock(ground.offset(dx, 0, dz), Blocks.OAK_PLANKS.defaultBlockState(), 2);
            }
        }
        // Loot chest inside
        BlockPos chestPos = ground.offset(2, 1, 2);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
            if (seed % 2 == 0) {
                LocationLoot.fillUsefulChest(chest, seed);
            } else {
                LocationLoot.fillJunkChest(chest, seed);
            }
        }
    }
}
