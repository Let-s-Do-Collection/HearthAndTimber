package net.satisfy.hearth_and_timber.core.item;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ScaffoldingBlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.Shapes;
import org.jetbrains.annotations.NotNull;

public class FrameworkBlockItem extends ScaffoldingBlockItem {
    private final Supplier<Block> extensionBlock;

    public FrameworkBlockItem(Block block, Supplier<Block> extensionBlock, Item.Properties properties) {
        super(block, properties);
        this.extensionBlock = extensionBlock;
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Direction clickedFace = context.getClickedFace();
        BlockPos supportPos = context.getClickedPos();
        Level level = context.getLevel();
        BlockPos targetPos = supportPos.relative(clickedFace);

        boolean isSidePlacement = clickedFace.getAxis().isHorizontal();
        boolean hasAirBelow = level.isEmptyBlock(targetPos.below());

        if (isSidePlacement && hasAirBelow) {
            BlockPlaceContext placeContext = new BlockPlaceContext(context);
            BlockState targetState = level.getBlockState(targetPos);
            if (!targetState.canBeReplaced(placeContext)) {
                return InteractionResult.FAIL;
            }
            Player player = context.getPlayer();
            ItemStack stack = context.getItemInHand();
            if (player != null && (!player.mayUseItemAt(targetPos, clickedFace, stack) || !level.mayInteract(player, targetPos))) {
                return InteractionResult.FAIL;
            }
            if (!level.isUnobstructed(null, Shapes.block().move(targetPos.getX(), targetPos.getY(), targetPos.getZ()))) {
                return InteractionResult.FAIL;
            }

            if (!level.isClientSide) {
                BlockState extensionState = extensionBlock.get().defaultBlockState();
                level.setBlock(targetPos, extensionState, 3);
                SoundType sound = extensionState.getSoundType();
                level.playSound(null, targetPos, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
                level.gameEvent(GameEvent.BLOCK_PLACE, targetPos, GameEvent.Context.of(player, extensionState));
                if (player == null || !player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return super.useOn(context);
    }
}