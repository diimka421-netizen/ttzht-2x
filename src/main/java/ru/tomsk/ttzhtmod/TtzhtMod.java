package ru.tomsk.ttzhtmod;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(TtzhtMod.MODID)
public class TtzhtMod {
    public static final String MODID = "ttzhtmod";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredBlock<Block> TTZHT_BUILDER_BLOCK = BLOCKS.register("ttzht_builder_block",
            () -> new TtzhtBuilderBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LODESTONE).strength(2.0f)));
    public static final DeferredItem<BlockItem> TTZHT_BUILDER_ITEM = ITEMS.registerSimpleBlockItem("ttzht_builder_block", TTZHT_BUILDER_BLOCK);

    public static final DeferredBlock<Block> FACADE_BEIGE_PANEL = BLOCKS.register("facade_beige_panel",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_SANDSTONE)));
    public static final DeferredItem<BlockItem> FACADE_BEIGE_ITEM = ITEMS.registerSimpleBlockItem("facade_beige_panel", FACADE_BEIGE_PANEL);

    public static final DeferredBlock<Block> FACADE_YELLOW_PANEL = BLOCKS.register("facade_yellow_panel",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.YELLOW_TERRACOTTA)));
    public static final DeferredItem<BlockItem> FACADE_YELLOW_ITEM = ITEMS.registerSimpleBlockItem("facade_yellow_panel", FACADE_YELLOW_PANEL);

    public static final DeferredBlock<Block> FACADE_BROWN_PLINTH = BLOCKS.register("facade_brown_plinth",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BROWN_CONCRETE)));
    public static final DeferredItem<BlockItem> FACADE_BROWN_ITEM = ITEMS.registerSimpleBlockItem("facade_brown_plinth", FACADE_BROWN_PLINTH);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TTZHT_TAB = CREATIVE_MODE_TABS.register("ttzht_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ttzhtmod"))
                    .icon(() -> new ItemStack(TTZHT_BUILDER_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(TTZHT_BUILDER_ITEM.get());
                        output.accept(FACADE_BEIGE_ITEM.get());
                        output.accept(FACADE_YELLOW_ITEM.get());
                        output.accept(FACADE_BROWN_ITEM.get());
                    })
                    .build());

    public TtzhtMod(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        LOGGER.info("TTZhT Tomsk 2x Scale Mod initialized!");
    }

    public static class TtzhtBuilderBlock extends Block {
        public TtzhtBuilderBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("Начинается генерация кампуса ТТЖТ (масштаб 2x в плане, человеческая высота)..."), true);
                buildCampus(level, pos);
                player.displayClientMessage(Component.literal("Кампус ТТЖТ успешно построен!"), false);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        private void set(Level level, BlockPos origin, int dx, int dy, int dz, BlockState state) {
            level.setBlock(origin.offset(dx, dy, dz), state, 2);
        }

        private void fill(Level level, BlockPos origin, int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
            int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
            int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
            int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        level.setBlock(origin.offset(x, y, z), state, 2);
                    }
                }
            }
        }

        private BlockState getFacadeBlock(int x, int y, int z) {
            if ((x / 4 + y / 4 + z / 4) % 3 == 0) {
                return Blocks.YELLOW_TERRACOTTA.defaultBlockState();
            }
            return Blocks.SMOOTH_SANDSTONE.defaultBlockState();
        }

        private void buildCampus(Level level, BlockPos origin) {
            BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
            BlockState asphalt = Blocks.GRAY_CONCRETE.defaultBlockState();
            BlockState concrete = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
            BlockState roof = Blocks.DEEPSLATE_TILES.defaultBlockState();
            BlockState glassBlock = Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
            BlockState redWall = Blocks.RED_CONCRETE.defaultBlockState();
            BlockState darkMetal = Blocks.BLACKSTONE.defaultBlockState();
            BlockState air = Blocks.AIR.defaultBlockState();

            fill(level, origin, -290, -1, -135, 145, -1, 90, grass);
            fill(level, origin, -290, 0, -135, 145, 18, 90, air);

            fill(level, origin, -300, -1, 65, 150, -1, 87, asphalt);
            fill(level, origin, -160, -1, -4, 43, -1, 7, asphalt);
            fill(level, origin, -90, -1, 7, 20, -1, 19, concrete);
            fill(level, origin, 24, -1, -36, 72, -1, 21, asphalt);

            buildMultiFloorBuilding(level, origin, -76, 20, 76, 52, 4, true, true);
            buildMultiFloorBuilding(level, origin, -104, 22, -76, 56, 2, false, false);
            buildMultiFloorBuilding(level, origin, 76, 22, 104, 54, 2, false, false);

            fill(level, origin, -11, 0, 52, 23, 0, 61, concrete);
            fill(level, origin, -10, 1, 52, 22, 1, 59, concrete);
            for (int x = -9; x <= 21; x++) {
                set(level, origin, x, 0, 62, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
                set(level, origin, x, 1, 60, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
            }
            int[] colsX = {-8, -1, 13, 20};
            for (int cx : colsX) {
                fill(level, origin, cx, 2, 58, cx, 5, 58, Blocks.QUARTZ_PILLAR.defaultBlockState());
            }
            fill(level, origin, -10, 6, 52, 22, 6, 60, concrete);
            fill(level, origin, -8, 7, 60, 4, 7, 60, darkMetal);
            fill(level, origin, 5, 7, 60, 8, 7, 60, redWall);

            fill(level, origin, 4, 2, 52, 8, 3, 52, air);
            placeDoubleDoor(level, origin, 5, 2, 52, Direction.NORTH);

            buildMultiFloorBuilding(level, origin, -150, -64, 16, -34, 4, true, false);
            buildMultiFloorBuilding(level, origin, -174, -60, -150, -36, 2, false, false);

            fill(level, origin, -6, 5, -34, 6, 5, 20, concrete);
            fill(level, origin, -6, 9, -34, 6, 9, 20, roof);
            fill(level, origin, -6, 6, -34, -6, 8, 20, Blocks.SMOOTH_SANDSTONE.defaultBlockState());
            fill(level, origin, 6, 6, -34, 6, 8, 20, Blocks.SMOOTH_SANDSTONE.defaultBlockState());
            fill(level, origin, -5, 6, -34, 5, 8, 20, air);
            fill(level, origin, -3, 6, 20, 3, 8, 21, air);
            fill(level, origin, -3, 6, -35, 3, 8, -34, air);
            for (int z = -28; z <= 14; z += 9) {
                fill(level, origin, -6, 7, z, -6, 7, z + 3, glassBlock);
                fill(level, origin, 6, 7, z, 6, 7, z + 3, glassBlock);
            }
            int[] pierZ = {-32, 18};
            for (int pz : pierZ) {
                fill(level, origin, -5, 0, pz, -4, 4, pz + 1, concrete);
                fill(level, origin, 4, 0, pz, 5, 4, pz + 1, concrete);
            }

            buildDormitory(level, origin);
            buildRailwayPolygon(level, origin);
            buildYardAndMonuments(level, origin);
            buildTreesAndFences(level, origin);
        }

        private void buildMultiFloorBuilding(Level level, BlockPos origin, int x1, int z1, int x2, int z2, int floors, boolean hasCorridor, boolean isMainKorpus1) {
            BlockState plinth = Blocks.BROWN_CONCRETE.defaultBlockState();
            BlockState roof = Blocks.DEEPSLATE_TILES.defaultBlockState();
            BlockState interiorWall = Blocks.WHITE_CONCRETE.defaultBlockState();
            BlockState floorTile = Blocks.POLISHED_ANDESITE.defaultBlockState();
            BlockState woodFloor = Blocks.OAK_PLANKS.defaultBlockState();
            BlockState glass = Blocks.GLASS_PANE.defaultBlockState();
            BlockState air = Blocks.AIR.defaultBlockState();

            int wallTopY = 1 + floors * 4;
            fill(level, origin, x1, 0, z1, x2, 1, z2, plinth);

            for (int x = x1; x <= x2; x++) {
                for (int y = 2; y <= wallTopY; y++) {
                    for (int z = z1; z <= z2; z++) {
                        boolean isBorderX = (x == x1 || x == x2);
                        boolean isBorderZ = (z == z1 || z == z2);
                        if (isBorderX || isBorderZ) {
                            set(level, origin, x, y, z, getFacadeBlock(x, y, z));
                        } else {
                            set(level, origin, x, y, z, air);
                        }
                    }
                }
            }

            for (int f = 0; f < floors; f++) {
                int floorY = 1 + f * 4;
                fill(level, origin, x1 + 1, floorY, z1 + 1, x2 - 1, floorY, z2 - 1, (f == 0) ? floorTile : woodFloor);

                for (int x = x1 + 4; x <= x2 - 5; x += 6) {
                    if (isMainKorpus1 && f == 0 && x >= 0 && x <= 12) continue;
                    fill(level, origin, x, floorY + 2, z1, x + 1, floorY + 3, z1, glass);
                    fill(level, origin, x, floorY + 2, z2, x + 1, floorY + 3, z2, glass);
                }

                for (int z = z1 + 4; z <= z2 - 5; z += 6) {
                    fill(level, origin, x1, floorY + 2, z, x1, floorY + 3, z + 1, glass);
                    fill(level, origin, x2, floorY + 2, z, x2, floorY + 3, z + 1, glass);
                }

                for (int x = x1 + 6; x <= x2 - 6; x += 10) {
                    for (int z = z1 + 6; z <= z2 - 6; z += 10) {
                        set(level, origin, x, floorY + 4, z, Blocks.SEA_LANTERN.defaultBlockState());
                    }
                }

                if (hasCorridor && (z2 - z1) >= 24) {
                    int midZ = (z1 + z2) / 2;
                    int corrZ1 = midZ - 2;
                    int corrZ2 = midZ + 2;

                    fill(level, origin, x1 + 1, floorY + 1, corrZ1, x2 - 1, floorY + 3, corrZ1, interiorWall);
                    fill(level, origin, x1 + 1, floorY + 1, corrZ2, x2 - 1, floorY + 3, corrZ2, interiorWall);

                    for (int rx = x1 + 14; rx <= x2 - 10; rx += 14) {
                        fill(level, origin, rx, floorY + 1, z1 + 1, rx, floorY + 3, corrZ1 - 1, interiorWall);
                        fill(level, origin, rx, floorY + 1, corrZ2 + 1, rx, floorY + 3, z2 - 1, interiorWall);

                        placeSingleDoor(level, origin, rx - 4, floorY + 1, corrZ1, Direction.SOUTH);
                        placeSingleDoor(level, origin, rx - 4, floorY + 1, corrZ2, Direction.NORTH);

                        furnishClassroom(level, origin, rx - 12, floorY + 1, z1 + 2, rx - 2, corrZ1 - 2, true);
                        furnishClassroom(level, origin, rx - 12, floorY + 1, corrZ2 + 2, rx - 2, z2 - 2, false);
                    }

                    if (isMainKorpus1 && f == 0) {
                        fill(level, origin, -6, 2, corrZ2, 18, 4, z2 - 1, air);
                        for (int tx = 1; tx <= 11; tx += 3) {
                            set(level, origin, tx, 2, 46, Blocks.IRON_BARS.defaultBlockState());
                            set(level, origin, tx + 1, 2, 46, Blocks.REDSTONE_BLOCK.defaultBlockState());
                        }
                        fill(level, origin, -12, 2, 44, -8, 2, 50, Blocks.OAK_PLANKS.defaultBlockState());
                        for (int gx = 16; gx <= 28; gx += 3) {
                            fill(level, origin, gx, 2, 44, gx, 3, 50, Blocks.IRON_BARS.defaultBlockState());
                        }
                    }

                    if (f < floors - 1) {
                        buildStaircase(level, origin, x1 + 5, floorY + 1, corrZ1 + 1);
                        buildStaircase(level, origin, x2 - 9, floorY + 1, corrZ1 + 1);
                    }
                }
            }

            fill(level, origin, x1 - 1, wallTopY + 1, z1 - 1, x2 + 1, wallTopY + 1, z2 + 1, roof);
            fill(level, origin, x1 + 2, wallTopY + 2, z1 + 2, x2 - 2, wallTopY + 2, z2 - 2, roof);
        }

        private void furnishClassroom(Level level, BlockPos origin, int x1, int y, int z1, int x2, int z2, boolean boardAtWest) {
            BlockState desk = Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
            BlockState chair = Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, boardAtWest ? Direction.WEST : Direction.EAST);
            BlockState board = Blocks.GREEN_CONCRETE.defaultBlockState();

            int wallX = boardAtWest ? x1 : x2;
            fill(level, origin, wallX, y + 1, z1 + 1, wallX, y + 2, z2 - 1, board);

            for (int x = x1 + 3; x <= x2 - 3; x += 3) {
                for (int z = z1 + 1; z <= z2 - 2; z += 3) {
                    set(level, origin, x, y, z, desk);
                    set(level, origin, x, y, z + 1, desk);
                    int chairX = boardAtWest ? x + 1 : x - 1;
                    set(level, origin, chairX, y, z, chair);
                    set(level, origin, chairX, y, z + 1, chair);
                }
            }
        }

        private void buildStaircase(Level level, BlockPos origin, int startX, int startY, int z) {
            for (int step = 0; step < 4; step++) {
                fill(level, origin, startX + step, startY + 3, z, startX + step, startY + 3, z + 2, Blocks.AIR.defaultBlockState());
                for (int dz = 0; dz <= 2; dz++) {
                    set(level, origin, startX + step, startY + step, z + dz,
                            Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST));
                }
            }
        }

        private void buildDormitory(Level level, BlockPos origin) {
            buildMultiFloorBuilding(level, origin, -280, 20, -144, 52, 5, true, false);
            buildMultiFloorBuilding(level, origin, -280, -24, -244, 20, 5, false, false);
            buildMultiFloorBuilding(level, origin, -176, 52, -144, 68, 5, false, false);
        }

        private void buildRailwayPolygon(Level level, BlockPos origin) {
            BlockState gravel = Blocks.GRAVEL.defaultBlockState();
            BlockState wood = Blocks.DARK_OAK_SLAB.defaultBlockState();
            BlockState rail = Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.NORTH_SOUTH);
            BlockState redWall = Blocks.RED_CONCRETE.defaultBlockState();
            BlockState redRoof = Blocks.RED_TERRACOTTA.defaultBlockState();
            BlockState white = Blocks.WHITE_CONCRETE.defaultBlockState();
            BlockState concrete = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
            BlockState darkMetal = Blocks.BLACKSTONE.defaultBlockState();
            BlockState glass = Blocks.GLASS_PANE.defaultBlockState();

            fill(level, origin, 43, 0, -130, 65, 0, 64, gravel);

            for (int z = -128; z <= 62; z += 2) {
                fill(level, origin, 46, 1, z, 50, 1, z, wood);
                fill(level, origin, 56, 1, z, 60, 1, z, wood);
            }
            for (int z = -128; z <= 62; z++) {
                set(level, origin, 47, 2, z, rail);
                set(level, origin, 49, 2, z, rail);
                set(level, origin, 57, 2, z, rail);
                set(level, origin, 59, 2, z, rail);
            }

            for (int z = -100; z <= 52; z += 40) {
                fill(level, origin, 43, 1, z, 43, 9, z, concrete);
                fill(level, origin, 43, 8, z, 61, 8, z, darkMetal);
            }
            fill(level, origin, 48, 8, -124, 48, 8, 60, Blocks.IRON_BARS.defaultBlockState());
            fill(level, origin, 58, 8, -124, 58, 8, 60, Blocks.IRON_BARS.defaultBlockState());

            fill(level, origin, 26, 0, -52, 41, 1, -36, concrete);
            fill(level, origin, 29, 2, -49, 39, 5, -39, redWall);
            fill(level, origin, 30, 2, -48, 38, 4, -40, Blocks.AIR.defaultBlockState());
            fill(level, origin, 27, 6, -51, 41, 6, -37, redRoof);
            fill(level, origin, 29, 7, -49, 39, 7, -39, redRoof);
            fill(level, origin, 32, 3, -39, 36, 4, -39, glass);
            placeSingleDoor(level, origin, 31, 2, -39, Direction.NORTH);

            fill(level, origin, 52, 0, -90, 70, 0, -74, concrete);
            fill(level, origin, 53, 1, -89, 69, 4, -75, redWall);
            fill(level, origin, 54, 1, -88, 68, 3, -76, Blocks.AIR.defaultBlockState());
            fill(level, origin, 52, 5, -90, 70, 5, -74, redRoof);

            fill(level, origin, 40, 0, -16, 44, 1, 16, white);
            fill(level, origin, 40, 1, -16, 40, 1, 16, redWall);

            buildTrainCar(level, origin, 45, 2, -10, 51, 37);
            buildTrainCar(level, origin, 55, 2, -64, 61, -17);
        }

        private void buildTrainCar(Level level, BlockPos origin, int x1, int yBase, int z1, int x2, int z2) {
            BlockState darkMetal = Blocks.BLACKSTONE.defaultBlockState();
            BlockState silver = Blocks.IRON_BLOCK.defaultBlockState();
            BlockState redStripe = Blocks.RED_CONCRETE.defaultBlockState();
            BlockState roof = Blocks.GRAY_CONCRETE.defaultBlockState();
            BlockState glass = Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();

            fill(level, origin, x1, yBase, z1, x2, yBase, z2, darkMetal);
            fill(level, origin, x1, yBase + 1, z1, x2, yBase + 3, z2, silver);
            fill(level, origin, x1, yBase + 1, z1, x2, yBase + 1, z2, redStripe);
            fill(level, origin, x1 + 1, yBase + 1, z1 + 1, x2 - 1, yBase + 3, z2 - 1, Blocks.AIR.defaultBlockState());
            fill(level, origin, x1, yBase + 4, z1, x2, yBase + 4, z2, roof);

            for (int z = z1 + 3; z <= z2 - 4; z += 4) {
                fill(level, origin, x1, yBase + 2, z, x1, yBase + 2, z + 1, glass);
                fill(level, origin, x2, yBase + 2, z, x2, yBase + 2, z + 1, glass);
            }
        }

        private void buildYardAndMonuments(Level level, BlockPos origin) {
            BlockState concrete = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
            BlockState beige = Blocks.SMOOTH_SANDSTONE.defaultBlockState();
            BlockState roof = Blocks.DEEPSLATE_TILES.defaultBlockState();
            BlockState darkMetal = Blocks.BLACKSTONE.defaultBlockState();
            BlockState granite = Blocks.POLISHED_GRANITE.defaultBlockState();
            BlockState redWall = Blocks.RED_CONCRETE.defaultBlockState();

            buildSimpleHall(level, origin, -124, -28, -90, -10, 4, beige, roof);
            buildSimpleHall(level, origin, -148, -28, -130, -8, 4, beige, roof);
            buildSimpleHall(level, origin, -96, -104, -68, -86, 4, concrete, roof);
            buildSimpleHall(level, origin, -64, -110, -20, -92, 4, beige, roof);
            for (int gx = -58; gx <= -28; gx += 12) {
                fill(level, origin, gx, 1, -92, gx + 5, 3, -92, darkMetal);
            }

            fill(level, origin, 65, 0, 55, 73, 0, 61, concrete);
            fill(level, origin, 67, 1, 57, 71, 3, 59, granite);
            fill(level, origin, 68, 4, 58, 70, 5, 58, Blocks.GOLD_BLOCK.defaultBlockState());

            fill(level, origin, 40, 0, 56, 47, 0, 62, concrete);
            fill(level, origin, 42, 1, 58, 45, 5, 60, granite);
            fill(level, origin, 43, 6, 59, 44, 6, 59, redWall);

            fill(level, origin, -264, -1, -48, -164, -1, -4, Blocks.TERRACOTTA.defaultBlockState());
            fill(level, origin, -260, 0, -31, -260, 2, -21, Blocks.WHITE_CONCRETE.defaultBlockState());
            fill(level, origin, -168, 0, -31, -168, 2, -21, Blocks.WHITE_CONCRETE.defaultBlockState());
        }

        private void buildSimpleHall(Level level, BlockPos origin, int x1, int z1, int x2, int z2, int h, BlockState wall, BlockState roof) {
            fill(level, origin, x1, 0, z1, x2, h, z2, wall);
            fill(level, origin, x1 + 1, 1, z1 + 1, x2 - 1, h - 1, z2 - 1, Blocks.AIR.defaultBlockState());
            fill(level, origin, x1 - 1, h + 1, z1 - 1, x2 + 1, h + 1, z2 + 1, roof);
        }

        private void buildTreesAndFences(Level level, BlockPos origin) {
            BlockState fence = Blocks.IRON_BARS.defaultBlockState();
            fill(level, origin, -130, 0, 63, 110, 1, 63, fence);
            fill(level, origin, -20, 0, 63, 32, 1, 63, Blocks.AIR.defaultBlockState());

            int[][] trees = {
                {-16, 59}, {-26, 59}, {-56, 59}, {26, 59}, {35, 59}, {52, 59}, {84, 59}, {93, 59},
                {-44, -24}, {-56, -24}, {-116, 12}, {-128, 12}, {97, 11}, {97, -3}, {99, -17}
            };
            for (int[] t : trees) {
                plantTree(level, origin, t[0], t[1]);
            }
        }

        private void plantTree(Level level, BlockPos origin, int x, int z) {
            fill(level, origin, x, 0, z, x, 4, z, Blocks.BIRCH_LOG.defaultBlockState());
            fill(level, origin, x - 2, 3, z - 2, x + 2, 5, z + 2, Blocks.BIRCH_LEAVES.defaultBlockState());
            fill(level, origin, x - 1, 6, z - 1, x + 1, 6, z + 1, Blocks.BIRCH_LEAVES.defaultBlockState());
        }

        private void placeSingleDoor(Level level, BlockPos origin, int x, int y, int z, Direction facing) {
            BlockState lower = Blocks.OAK_DOOR.defaultBlockState()
                    .setValue(DoorBlock.FACING, facing)
                    .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
            BlockState upper = Blocks.OAK_DOOR.defaultBlockState()
                    .setValue(DoorBlock.FACING, facing)
                    .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
            set(level, origin, x, y, z, lower);
            set(level, origin, x, y + 1, z, upper);
        }

        private void placeDoubleDoor(Level level, BlockPos origin, int x, int y, int z, Direction facing) {
            placeSingleDoor(level, origin, x, y, z, facing);
            placeSingleDoor(level, origin, x + 1, y, z, facing);
        }
    }
}
