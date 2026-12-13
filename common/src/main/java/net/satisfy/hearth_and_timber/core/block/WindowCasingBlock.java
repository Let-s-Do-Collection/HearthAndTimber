package net.satisfy.hearth_and_timber.core.block;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.hearth_and_timber.core.block.entity.WindowCasingBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WindowCasingBlock extends Block implements SimpleWaterloggedBlock, EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final EnumProperty<WindowCasingFrame> FRAME = EnumProperty.create("frame", WindowCasingFrame.class);

    private static final VoxelShape POT_N = Block.box(5, 0, 9, 11, 6, 15);
    private static final VoxelShape POT_S = Block.box(5, 0, 1, 11, 6, 7);
    private static final VoxelShape POT_E = Block.box(1, 0, 5, 7, 6, 11);
    private static final VoxelShape POT_W = Block.box(9, 0, 5, 15, 6, 11);

    private static final VoxelShape NORTH_PLANE = Block.box(0, 0, 14, 16, 16, 16);
    private static final VoxelShape SOUTH_PLANE = Block.box(0, 0, 0, 16, 16, 2);
    private static final VoxelShape EAST_PLANE = Block.box(0, 0, 0, 2, 16, 16);
    private static final VoxelShape WEST_PLANE = Block.box(14, 0, 0, 16, 16, 16);

    private static final VoxelShape NORTH_LEFT = Block.box(14, 0, 14, 16, 16, 16);
    private static final VoxelShape NORTH_RIGHT = Block.box(0, 0, 14, 2, 16, 16);
    private static final VoxelShape NORTH_TOP = Block.box(0, 14, 14, 16, 16, 16);
    private static final VoxelShape NORTH_BOTTOM = Block.box(0, 0, 14, 16, 2, 16);

    private static final VoxelShape SOUTH_LEFT = Block.box(0, 0, 0, 2, 16, 2);
    private static final VoxelShape SOUTH_RIGHT = Block.box(14, 0, 0, 16, 16, 2);
    private static final VoxelShape SOUTH_TOP = Block.box(0, 14, 0, 16, 16, 2);
    private static final VoxelShape SOUTH_BOTTOM = Block.box(0, 0, 0, 16, 2, 2);

    private static final VoxelShape EAST_LEFT = Block.box(0, 0, 14, 2, 16, 16);
    private static final VoxelShape EAST_RIGHT = Block.box(0, 0, 0, 2, 16, 2);
    private static final VoxelShape EAST_TOP = Block.box(0, 14, 0, 2, 16, 16);
    private static final VoxelShape EAST_BOTTOM = Block.box(0, 0, 0, 2, 2, 16);

    private static final VoxelShape WEST_LEFT = Block.box(14, 0, 0, 16, 16, 2);
    private static final VoxelShape WEST_RIGHT = Block.box(14, 0, 14, 16, 16, 16);
    private static final VoxelShape WEST_TOP = Block.box(14, 14, 0, 16, 16, 16);
    private static final VoxelShape WEST_BOTTOM = Block.box(14, 0, 0, 16, 2, 16);

    public WindowCasingBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false)
                .setValue(FRAME, WindowCasingFrame.TOP_BOTTOM_LEFT_RIGHT));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER)
                .setValue(FRAME, WindowCasingFrame.TOP_BOTTOM_LEFT_RIGHT);
        return updateConnections(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    public @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        BlockState updated = updateConnections(state, level, pos);
        if (!updated.getValue(FRAME).bottom() && hasPot(level, pos) && level instanceof Level realLevel && !realLevel.isClientSide) {
            removePot(realLevel, pos, true);
        }
        return updated;
    }

    private boolean isConnected(LevelAccessor level, BlockPos pos, Direction facing) {
        BlockState other = level.getBlockState(pos);
        return other.getBlock() instanceof WindowCasingBlock && other.getValue(FACING) == facing;
    }

    private boolean hasSameBelow(LevelAccessor level, BlockPos pos, Direction facing) {
        BlockState below = level.getBlockState(pos.below());
        return below.getBlock() instanceof WindowCasingBlock && below.getValue(FACING) == facing;
    }

    private static @Nullable WindowCasingBlockEntity casing(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof WindowCasingBlockEntity windowCasingBlockEntity ? windowCasingBlockEntity : null;
    }

    private static boolean hasPot(BlockGetter level, BlockPos pos) {
        WindowCasingBlockEntity windowCasingBlockEntity = casing(level, pos);
        return windowCasingBlockEntity != null && windowCasingBlockEntity.hasPot();
    }

    private static boolean isBottomToggled(BlockGetter level, BlockPos pos) {
        WindowCasingBlockEntity windowCasingBlockEntity = casing(level, pos);
        return windowCasingBlockEntity != null && windowCasingBlockEntity.isBottomToggled();
    }

    private static Direction leftOf(Direction facing) {
        return facing.getClockWise();
    }

    private BlockState updateConnections(BlockState state, LevelAccessor level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        Direction leftDir = leftOf(facing);
        Direction rightDir = leftDir.getOpposite();

        boolean up = isConnected(level, pos.above(), facing);
        boolean down = hasSameBelow(level, pos, facing);
        boolean leftConnected = isConnected(level, pos.relative(leftDir), facing);
        boolean rightConnected = isConnected(level, pos.relative(rightDir), facing);

        boolean bottom = state.getValue(FRAME).bottom();
        if (!isBottomToggled(level, pos)) {
            bottom = !down;
        }

        boolean innerTopLeft = up && leftConnected && !isConnected(level, pos.above().relative(leftDir), facing);
        boolean innerTopRight = up && rightConnected && !isConnected(level, pos.above().relative(rightDir), facing);
        boolean innerBottomLeft = !bottom && down && leftConnected && !isConnected(level, pos.below().relative(leftDir), facing);
        boolean innerBottomRight = !bottom && down && rightConnected && !isConnected(level, pos.below().relative(rightDir), facing);

        return state.setValue(FRAME, WindowCasingFrame.of(!up, bottom, !leftConnected, !rightConnected, innerTopLeft, innerTopRight, innerBottomLeft, innerBottomRight));
    }

    private void refreshDiagonals(Level level, BlockPos pos, Direction facing) {
        Direction leftDir = leftOf(facing);
        for (BlockPos vertical : new BlockPos[]{pos.above(), pos.below()}) {
            for (Direction side : new Direction[]{leftDir, leftDir.getOpposite()}) {
                BlockPos diagonal = vertical.relative(side);
                BlockState other = level.getBlockState(diagonal);
                if (other.getBlock() instanceof WindowCasingBlock casing && other.getValue(FACING) == facing) {
                    BlockState updated = casing.updateConnections(other, level, diagonal);
                    if (updated != other) {
                        level.setBlock(diagonal, updated, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && !oldState.is(state.getBlock())) {
            refreshDiagonals(level, pos, state.getValue(FACING));
        }
    }

    @Override
    public @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.FLOWER_POT)) {
            if (hasPot(level, pos)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (!state.getValue(FRAME).bottom()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (hit.getDirection() != state.getValue(FACING)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

            double hitY = hit.getLocation().y - pos.getY();
            if (hitY >= 0.5) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

            if (!level.isClientSide) {
                WindowCasingBlockEntity windowCasingBlockEntity = casing(level, pos);
                if (windowCasingBlockEntity != null) {
                    windowCasingBlockEntity.setPot(true);
                    level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (hasPot(level, pos) && stack.is(ItemTags.SMALL_FLOWERS)) {
            if (!level.isClientSide) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof WindowCasingBlockEntity windowCasingBlockEntity && windowCasingBlockEntity.getFlower().isEmpty()) {
                    windowCasingBlockEntity.setFlower(stack.copyWithCount(1));
                    level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!(stack.getItem() instanceof AxeItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (hit.getDirection() != state.getValue(FACING)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        double hitY = hit.getLocation().y - pos.getY();
        if (hitY >= 0.5) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        boolean newBottom = !state.getValue(FRAME).bottom();

        if (!level.isClientSide) {
            WindowCasingBlockEntity windowCasingBlockEntity = casing(level, pos);
            if (windowCasingBlockEntity != null) {
                windowCasingBlockEntity.setBottomToggled(true);
            }
            if (!newBottom && hasPot(level, pos)) {
                removePot(level, pos, !player.getAbilities().instabuild);
            }
            BlockState newState = updateConnections(state.setValue(FRAME, state.getValue(FRAME).withBottom(newBottom)), level, pos);
            level.setBlock(pos, newState, Block.UPDATE_CLIENTS);
            level.sendBlockUpdated(pos, newState, newState, Block.UPDATE_CLIENTS);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.levelEvent(2001, pos, Block.getId(state));
            }
        }

        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private void removePot(Level level, BlockPos pos, boolean drop) {
        if (level.getBlockEntity(pos) instanceof WindowCasingBlockEntity windowCasingBlockEntity) {
            ItemStack flower = windowCasingBlockEntity.getFlower();
            if (drop && !flower.isEmpty()) {
                Block.popResource(level, pos, flower.copy());
            }
            windowCasingBlockEntity.setFlower(ItemStack.EMPTY);
            windowCasingBlockEntity.setPot(false);
            BlockState current = level.getBlockState(pos);
            level.sendBlockUpdated(pos, current, current, Block.UPDATE_CLIENTS);
        }
        if (drop) {
            Block.popResource(level, pos, new ItemStack(Items.FLOWER_POT));
        }
    }

    @Override
    public @NotNull BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.getAbilities().instabuild && level.getBlockEntity(pos) instanceof WindowCasingBlockEntity windowCasingBlockEntity) {
            windowCasingBlockEntity.skipDrops();
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && !state.is(newState.getBlock())
                && level.getBlockEntity(pos) instanceof WindowCasingBlockEntity windowCasingBlockEntity && windowCasingBlockEntity.hasPot() && windowCasingBlockEntity.shouldDrop()) {
            removePot(level, pos, true);
        }
        if (!level.isClientSide && !state.is(newState.getBlock())) {
            refreshDiagonals(level, pos, state.getValue(FACING));
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    public void migrateLegacy(Level level, BlockPos pos, BlockState state, WindowCasingBlockEntity windowCasingBlockEntity) {
        if (windowCasingBlockEntity.hasPot() && hasSameBelow(level, pos, state.getValue(FACING))) {
            windowCasingBlockEntity.setBottomToggled(true);
        }
        BlockState updated = updateConnections(state, level, pos);
        if (updated != state) {
            level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
        }
        level.sendBlockUpdated(pos, updated, updated, Block.UPDATE_CLIENTS);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WindowCasingBlockEntity(pos, state);
    }
    @Override
    public @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        WindowCasingFrame frame = state.getValue(FRAME);
        boolean pot = hasPot(level, pos);
        VoxelShape shape = Shapes.empty();

        if (facing == Direction.NORTH) {
            if (frame.left()) shape = Shapes.or(shape, NORTH_LEFT);
            if (frame.right()) shape = Shapes.or(shape, NORTH_RIGHT);
            if (frame.top()) shape = Shapes.or(shape, NORTH_TOP);
            if (frame.bottom()) shape = Shapes.or(shape, NORTH_BOTTOM);
            if (pot) shape = Shapes.or(shape, POT_N);
            if (shape.isEmpty()) shape = NORTH_PLANE;
        } else if (facing == Direction.SOUTH) {
            if (frame.left()) shape = Shapes.or(shape, SOUTH_LEFT);
            if (frame.right()) shape = Shapes.or(shape, SOUTH_RIGHT);
            if (frame.top()) shape = Shapes.or(shape, SOUTH_TOP);
            if (frame.bottom()) shape = Shapes.or(shape, SOUTH_BOTTOM);
            if (pot) shape = Shapes.or(shape, POT_S);
            if (shape.isEmpty()) shape = SOUTH_PLANE;
        } else if (facing == Direction.EAST) {
            if (frame.left()) shape = Shapes.or(shape, EAST_LEFT);
            if (frame.right()) shape = Shapes.or(shape, EAST_RIGHT);
            if (frame.top()) shape = Shapes.or(shape, EAST_TOP);
            if (frame.bottom()) shape = Shapes.or(shape, EAST_BOTTOM);
            if (pot) shape = Shapes.or(shape, POT_E);
            if (shape.isEmpty()) shape = EAST_PLANE;
        } else if (facing == Direction.WEST) {
            if (frame.left()) shape = Shapes.or(shape, WEST_LEFT);
            if (frame.right()) shape = Shapes.or(shape, WEST_RIGHT);
            if (frame.top()) shape = Shapes.or(shape, WEST_TOP);
            if (frame.bottom()) shape = Shapes.or(shape, WEST_BOTTOM);
            if (pot) shape = Shapes.or(shape, POT_W);
            if (shape.isEmpty()) shape = WEST_PLANE;
        }

        return shape;
    }

    @Override
    public @NotNull VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED, FRAME);
    }

    @Override
    public @NotNull FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, Item.TooltipContext tooltipContext, List<Component> list, TooltipFlag tooltipFlag) {
        int beige = 0xF5DEB3;
        int gold = 0xFFD700;
        if (!Screen.hasShiftDown()) {
            Component key = Component.literal("[SHIFT]").withStyle(Style.EMPTY.withColor(TextColor.fromRgb(gold)));
            list.add(Component.translatable("tooltip.hearth_and_timber.tooltip_information.hold", key).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(beige))));
            return;
        }
        list.add(Component.translatable("tooltip.hearth_and_timber.window_casing.info_0").withStyle(Style.EMPTY.withColor(TextColor.fromRgb(beige))));
        list.add(Component.empty());
        list.add(Component.translatable("tooltip.hearth_and_timber.window_casing.info_1").withStyle(Style.EMPTY.withColor(TextColor.fromRgb(beige))));
    }
}