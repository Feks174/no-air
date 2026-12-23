package com.dontbreathe.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Miniature destroyed Moscow, Unturned-style: minimalist but with clear city landmarks.
 * A central "Kremlin" spire, a metro entrance, ruined apartment blocks and a highway ring.
 */
public class MoscowRuinFeature extends Feature<NoneFeatureConfiguration> {
    public MoscowRuinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();

        buildKremlin(level, origin);
        buildMetroEntrance(level, origin.offset(12, 0, 0));
        buildApartmentBlock(level, origin.offset(-14, 0, -6), 101);
        buildApartmentBlock(level, origin.offset(-14, 0, 8), 202);
        buildApartmentBlock(level, origin.offset(10, 0, 14), 303);
        buildHighwayRing(level, origin);

        return true;
    }

    /** Central spire — the Kremlin landmark. */
    private void buildKremlin(WorldGenLevel level, BlockPos center) {
        BlockPos ground = level.getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, center);
        for (int y = 0; y < 12; y++) {
            int radius = Math.max(0, 3 - y / 4);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius || Math.abs(dz) == radius || y == 11) {
                        level.setBlock(ground.offset(dx, y, dz),
                                y > 8 ? Blocks.GOLD_BLOCK.defaultBlockState()
                                        : Blocks.STONE_BRICKS.defaultBlockState(), 2);
                    }
                }
            }
        }
        // Loot at the base
        BlockPos chestPos = ground.offset(2, 0, 0);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
            LocationLoot.fillUsefulChest(chest, 777);
        }
    }

    /** Metro entrance landmark. */
    private void buildMetroEntrance(WorldGenLevel level, BlockPos pos) {
        BlockPos ground = level.getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, pos);
        level.setBlock(ground, Blocks.STONE_BRICKS.defaultBlockState(), 2);
        level.setBlock(ground.north(), Blocks.STONE_BRICKS.defaultBlockState(), 2);
        level.setBlock(ground.north().above(), Blocks.STONE_BRICKS.defaultBlockState(), 2);
        level.setBlock(ground.north().above(2), Blocks.OAK_PLANKS.defaultBlockState(), 2);
        // Stairs going down
        for (int i = 1; i <= 3; i++) {
            level.setBlock(ground.south().below(i), Blocks.STONE_BRICKS.defaultBlockState(), 2);
        }
        BlockPos chestPos = ground.east();
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
            LocationLoot.fillUsefulChest(chest, 888);
        }
    }

    /** Ruined apartment block — tall, broken. */
    private void buildApartmentBlock(WorldGenLevel level, BlockPos pos, int seed) {
        BlockPos ground = level.getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, pos);
        int height = 8 + (seed % 5);
        for (int y = 0; y < height; y++) {
            for (int dx = 0; dx < 7; dx++) {
                for (int dz = 0; dz < 7; dz++) {
                    boolean edge = dx == 0 || dx == 6 || dz == 0 || dz == 6;
                    if (!edge) continue;
                    if ((dx * 3 + dz * 5 + y * 7 + seed) % 4 == 0) continue; // holes
                    level.setBlock(ground.offset(dx, y, dz),
                            y % 3 == 0 ? Blocks.COBBLESTONE.defaultBlockState()
                                    : Blocks.OAK_PLANKS.defaultBlockState(), 2);
                }
            }
        }
        // Roof partially collapsed
        for (int dx = 0; dx < 7; dx++) {
            for (int dz = 0; dz < 7; dz++) {
                if ((dx + dz + seed) % 3 != 0) {
                    level.setBlock(ground.offset(dx, height, dz), Blocks.OAK_PLANKS.defaultBlockState(), 2);
                }
            }
        }
        // Loot inside
        BlockPos chestPos = ground.offset(3, 1, 3);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
            if (seed % 3 == 0) {
                LocationLoot.fillUsefulChest(chest, seed);
            } else {
                LocationLoot.fillJunkChest(chest, seed);
            }
        }
    }

    /** Broken highway ring segment around the city. */
    private void buildHighwayRing(WorldGenLevel level, BlockPos center) {
        for (int i = -20; i <= 20; i++) {
            if (i % 5 == 0) continue; // gaps
            BlockPos p1 = level.getHeightmapPos(
                    net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG,
                    center.offset(i, 0, -20));
            BlockPos p2 = level.getHeightmapPos(
                    net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG,
                    center.offset(-20, 0, i));
            level.setBlock(p1.below(), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
            level.setBlock(p2.below(), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
        }
    }
}
