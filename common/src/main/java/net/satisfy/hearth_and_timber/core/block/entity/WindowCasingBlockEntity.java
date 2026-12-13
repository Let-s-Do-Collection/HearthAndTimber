package net.satisfy.hearth_and_timber.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.hearth_and_timber.core.block.WindowCasingBlock;
import net.satisfy.hearth_and_timber.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class WindowCasingBlockEntity extends BlockEntity {
    private static final Set<WindowCasingBlockEntity> PENDING_MIGRATION = ConcurrentHashMap.newKeySet();

    private ItemStack flower = ItemStack.EMPTY;
    private boolean skipDrops;
    private boolean pot;
    private boolean bottomToggled;
    private boolean legacy;

    public WindowCasingBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.WINDOW_CASING_BLOCK_ENTITY.get(), pos, state);
    }

    public static void migratePending(ServerLevel level) {
        if (PENDING_MIGRATION.isEmpty()) {
            return;
        }
        Iterator<WindowCasingBlockEntity> iterator = PENDING_MIGRATION.iterator();
        while (iterator.hasNext()) {
            WindowCasingBlockEntity windowCasingBlockEntity = iterator.next();
            if (windowCasingBlockEntity.isRemoved() || !windowCasingBlockEntity.legacy) {
                iterator.remove();
                continue;
            }
            if (windowCasingBlockEntity.getLevel() != level) {
                continue;
            }
            BlockPos pos = windowCasingBlockEntity.getBlockPos();
            if (!level.isLoaded(pos.offset(-1, 0, -1)) || !level.isLoaded(pos.offset(1, 0, -1)) || !level.isLoaded(pos.offset(-1, 0, 1)) || !level.isLoaded(pos.offset(1, 0, 1))) {
                continue;
            }
            iterator.remove();
            windowCasingBlockEntity.legacy = false;
            windowCasingBlockEntity.setChanged();
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof WindowCasingBlock windowCasingBlock && level.getBlockEntity(pos) == windowCasingBlockEntity) {
                windowCasingBlock.migrateLegacy(level, pos, state, windowCasingBlockEntity);
            }
        }
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (legacy && !level.isClientSide) {
            PENDING_MIGRATION.add(this);
        }
    }

    public void skipDrops() {
        skipDrops = true;
    }

    public boolean shouldDrop() {
        return !skipDrops;
    }

    public boolean hasPot() {
        return pot;
    }

    public void setPot(boolean pot) {
        this.pot = pot;
        setChanged();
    }

    public boolean isBottomToggled() {
        return bottomToggled;
    }

    public void setBottomToggled(boolean bottomToggled) {
        this.bottomToggled = bottomToggled;
        setChanged();
    }

    public ItemStack getFlower() {
        return flower;
    }

    public void setFlower(ItemStack stack) {
        flower = stack;
        setChanged();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        flower = tag.contains("Flower") ? ItemStack.parseOptional(provider, tag.getCompound("Flower")) : ItemStack.EMPTY;
        legacy = !tag.contains("Pot");
        pot = legacy ? !flower.isEmpty() : tag.getBoolean("Pot");
        bottomToggled = tag.getBoolean("BottomToggled");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        if (!flower.isEmpty()) {
            tag.put("Flower", flower.save(provider, new CompoundTag()));
        }
        if (legacy) {
            return;
        }
        tag.putBoolean("Pot", pot);
        tag.putBoolean("BottomToggled", bottomToggled);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        CompoundTag tag = super.getUpdateTag(provider);
        saveAdditional(tag, provider);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
