package net.satisfy.hearth_and_timber.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.hearth_and_timber.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;

public class WindowCasingBlockEntity extends BlockEntity {
    private ItemStack flower = ItemStack.EMPTY;
    private boolean skipDrops;
    private boolean pot;
    private boolean bottomToggled;

    public WindowCasingBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.WINDOW_CASING_BLOCK_ENTITY.get(), pos, state);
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
        pot = tag.contains("Pot") ? tag.getBoolean("Pot") : !flower.isEmpty();
        bottomToggled = tag.getBoolean("BottomToggled");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        if (!flower.isEmpty()) {
            tag.put("Flower", flower.save(provider, new CompoundTag()));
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
