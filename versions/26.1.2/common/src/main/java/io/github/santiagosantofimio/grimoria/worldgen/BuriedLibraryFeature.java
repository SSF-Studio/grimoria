package io.github.santiagosantofimio.grimoria.worldgen;

import net.minecraft.world.entity.EntitySpawnReason;
import com.mojang.serialization.Codec;
import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import io.github.santiagosantofimio.grimoria.ModEntities;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

public class BuriedLibraryFeature extends Feature<NoneFeatureConfiguration> {

    public static final int HALF = 10;
    public static final int CEILING = 9;
    public static final int GALLERY = 4;
    public static final int SHAFT_X = 5;
    public static final int MIN_COVER = 6;
    private static final ResourceKey<LootTable> CHEST = ResourceKey.create(Registries.LOOT_TABLE, Constants.id("chests/buried_library"));
    private static final ResourceKey<LootTable> VAULT = ResourceKey.create(Registries.LOOT_TABLE, Constants.id("chests/buried_library_vault"));

    public BuriedLibraryFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!canBury(level, origin)) {
            return false;
        }
        build(level, random, origin, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX() + SHAFT_X, origin.getZ()));
        return true;
    }

    public void build(WorldGenLevel level, RandomSource random, BlockPos origin, int surface) {
        hall(level, random, origin);
        gallery(level, random, origin);
        pillars(level, origin);
        shelves(level, random, origin);
        floorAndCircle(level, random, origin);
        lamps(level, origin);
        chests(level, random, origin);
        guardians(level, random, origin);
        shaft(level, random, origin, surface);
        marker(level, random, origin, surface);
    }

    private static boolean canBury(WorldGenLevel level, BlockPos origin) {
        int minY = level.getMinY() + 6;
        if (origin.getY() < minY) {
            return false;
        }
        for (int x = -HALF; x <= HALF; x += HALF) {
            for (int z = -HALF; z <= HALF; z += HALF) {
                int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX() + x, origin.getZ() + z);
                if (surface - (origin.getY() + CEILING) < MIN_COVER) {
                    return false;
                }
            }
        }
        int shaftSurface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX() + SHAFT_X, origin.getZ());
        return level.getFluidState(new BlockPos(origin.getX() + SHAFT_X, shaftSurface - 1, origin.getZ())).isEmpty();
    }

    private static BlockState masonry(RandomSource random) {
        int roll = random.nextInt(10);
        if (roll < 5) {
            return ModContent.ARCANE_BRICKS.get().defaultBlockState();
        }
        if (roll < 8) {
            return Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        }
        return roll == 8 ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState();
    }

    private void hall(WorldGenLevel level, RandomSource random, BlockPos origin) {
        for (int x = -HALF; x <= HALF; x++) {
            for (int z = -HALF; z <= HALF; z++) {
                boolean edge = Math.abs(x) == HALF || Math.abs(z) == HALF;
                for (int y = -1; y <= CEILING; y++) {
                    boolean shell = edge || y == -1 || y == CEILING;
                    setBlock(level, origin.offset(x, y, z), shell ? masonry(random) : Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    private void gallery(WorldGenLevel level, RandomSource random, BlockPos origin) {
        for (int x = -9; x <= 9; x++) {
            for (int z = -9; z <= 9; z++) {
                int ring = Math.max(Math.abs(x), Math.abs(z));
                if (ring < 7) {
                    continue;
                }
                boolean stairHole = (z == -7 && x >= -6 && x <= -3) || (z == 7 && x >= 3 && x <= 6);
                boolean shaftPillar = x == 7 && z == 0;
                if (!stairHole && !shaftPillar) {
                    setBlock(level, origin.offset(x, GALLERY, z), Blocks.DARK_OAK_PLANKS.defaultBlockState());
                }
            }
        }
        for (int step = 0; step < 4; step++) {
            BlockState north = Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST);
            BlockState south = Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST);
            setBlock(level, origin.offset(-6 + step, step, -7), north);
            setBlock(level, origin.offset(6 - step, step, 7), south);
            for (int below = 0; below < step; below++) {
                setBlock(level, origin.offset(-6 + step, below, -7), masonry(random));
                setBlock(level, origin.offset(6 - step, below, 7), masonry(random));
            }
        }
    }

    private void pillars(WorldGenLevel level, BlockPos origin) {
        int[][] spots = {{-7, -7}, {7, -7}, {-7, 7}, {7, 7}, {-7, 0}, {0, -7}, {0, 7}};
        for (int[] spot : spots) {
            for (int y = 0; y < GALLERY; y++) {
                setBlock(level, origin.offset(spot[0], y, spot[1]), ModContent.CHISELED_ARCANE_BRICKS.get().defaultBlockState());
            }
        }
        for (int y = 0; y < CEILING; y++) {
            setBlock(level, origin.offset(7, y, 0), ModContent.CHISELED_ARCANE_BRICKS.get().defaultBlockState());
        }
    }

    private void shelves(WorldGenLevel level, RandomSource random, BlockPos origin) {
        for (int along = -8; along <= 8; along++) {
            for (int[] level0 : new int[][]{{0, 3}, {GALLERY + 1, CEILING - 1}}) {
                for (int y = level0[0]; y <= level0[1]; y++) {
                    int[][] cells = {{along, -9}, {along, 9}, {-9, along}, {9, along}};
                    for (int[] cell : cells) {
                        if (random.nextInt(8) == 0) {
                            continue;
                        }
                        BlockState state = random.nextInt(14) == 0 ? Blocks.COBWEB.defaultBlockState() : Blocks.BOOKSHELF.defaultBlockState();
                        setBlock(level, origin.offset(cell[0], y, cell[1]), state);
                    }
                }
            }
        }
    }

    private void floorAndCircle(WorldGenLevel level, RandomSource random, BlockPos origin) {
        for (int x = -9; x <= 9; x++) {
            for (int z = -9; z <= 9; z++) {
                int distance = x * x + z * z;
                BlockState state = (x + z) % 2 == 0 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState();
                if (distance >= 16 && distance <= 20 || distance <= 2) {
                    state = ModContent.CHISELED_ARCANE_BRICKS.get().defaultBlockState();
                } else if (distance > 20 && distance <= 27 && random.nextInt(3) == 0) {
                    state = ModContent.ARCANE_BRICKS.get().defaultBlockState();
                }
                setBlock(level, origin.offset(x, -1, z), state);
            }
        }
    }

    private void lamps(WorldGenLevel level, BlockPos origin) {
        int[][] floor = {{-4, -4}, {4, 4}, {-4, 4}, {4, -4}};
        for (int[] spot : floor) {
            setBlock(level, origin.offset(spot[0], 0, spot[1]), ModContent.ETHER_LAMP.get().defaultBlockState());
        }
        int[][] gallery = {{-7, -7}, {7, -7}, {-7, 7}, {7, 7}, {0, -7}, {0, 7}, {-7, 0}};
        for (int[] spot : gallery) {
            setBlock(level, origin.offset(spot[0], GALLERY + 1, spot[1]), ModContent.ETHER_LAMP.get().defaultBlockState());
        }
    }

    private void guardians(WorldGenLevel level, RandomSource random, BlockPos origin) {
        int golems = GrimoriaConfig.get().libraryGolems();
        int[][] posts = {{-5, 4}, {-5, -4}, {2, 5}, {2, -5}, {-2, 0}, {3, 3}};
        for (int i = 0; i < golems; i++) {
            spawn(level, ModEntities.INK_GOLEM.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE), origin.offset(posts[i % posts.length][0], 0, posts[i % posts.length][1]), random);
        }
        if (GrimoriaConfig.get().libraryArchivist()) {
            spawn(level, ModEntities.ARCHIVIST.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE), origin, random);
        }
        int tomes = GrimoriaConfig.get().libraryTomes();
        for (int i = 0; i < tomes; i++) {
            spawn(level, ModEntities.WANDERING_TOME.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE), origin.offset(random.nextInt(7) - 3, 3 + random.nextInt(2), random.nextInt(7) - 3), random);
        }
    }

    private void spawn(WorldGenLevel level, Mob mob, BlockPos pos, RandomSource random) {
        if (mob == null) {
            return;
        }
        mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
    }

    private void chests(WorldGenLevel level, RandomSource random, BlockPos origin) {
        int[][] corners = {{-8, -8}, {8, -8}, {-8, 8}, {8, 8}};
        for (int[] corner : corners) {
            BlockPos pos = origin.offset(corner[0], 0, corner[1]);
            setBlock(level, pos, Blocks.CHEST.defaultBlockState());
            RandomizableContainer.setBlockEntityLootTable(level, random, pos, corner[0] < 0 && corner[1] < 0 ? VAULT : CHEST);
        }
    }

    private void shaft(WorldGenLevel level, RandomSource random, BlockPos origin, int surface) {
        int centerX = origin.getX() + SHAFT_X;
        int top = surface - origin.getY();
        for (int y = CEILING; y <= top; y++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    boolean inside = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
                    BlockPos pos = new BlockPos(centerX + dx, origin.getY() + y, origin.getZ() + dz);
                    if (inside) {
                        setBlock(level, pos, Blocks.AIR.defaultBlockState());
                    } else if (y < top) {
                        setBlock(level, pos, masonry(random));
                    }
                }
            }
        }
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST);
        for (int y = 1; y < top; y++) {
            setBlock(level, new BlockPos(centerX + 1, origin.getY() + y, origin.getZ()), ladder);
        }
    }

    private void marker(WorldGenLevel level, RandomSource random, BlockPos origin, int surface) {
        int centerX = origin.getX() + SHAFT_X;
        int centerZ = origin.getZ();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int ring = Math.max(Math.abs(dx), Math.abs(dz));
                BlockPos ground = new BlockPos(centerX + dx, surface - 1, centerZ + dz);
                if (ring == 2 && random.nextInt(4) != 0) {
                    setBlock(level, ground, Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
                } else if (ring == 3 && random.nextInt(2) == 0) {
                    setBlock(level, ground, Blocks.COBBLESTONE.defaultBlockState());
                }
                if (ring <= 4 && ring >= 2) {
                    for (int y = 0; y < 6; y++) {
                        BlockPos clear = new BlockPos(centerX + dx, surface + y, centerZ + dz);
                        if (!level.getBlockState(clear).isAir() && level.getBlockState(clear).canBeReplaced()) {
                            setBlock(level, clear, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }
        }
        int[][] pillars = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
        for (int[] pillar : pillars) {
            int height = 2 + random.nextInt(3);
            for (int y = 0; y < height; y++) {
                BlockState state = y == height - 1 && random.nextBoolean() ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
                setBlock(level, new BlockPos(centerX + pillar[0], surface + y, centerZ + pillar[1]), state);
            }
        }
        setBlock(level, new BlockPos(centerX, surface, centerZ - 3), Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.SOUTH));
        setBlock(level, new BlockPos(centerX, surface - 1, centerZ - 3), Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
    }
}
