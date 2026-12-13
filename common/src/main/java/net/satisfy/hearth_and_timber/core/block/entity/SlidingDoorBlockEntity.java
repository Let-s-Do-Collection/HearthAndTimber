package net.satisfy.hearth_and_timber.core.block.entity;

import net.satisfy.hearth_and_timber.platform.PlatformHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.hearth_and_timber.core.block.SlidingBarnDoorBlock;
import net.satisfy.hearth_and_timber.core.block.SlidingHayloftDoorBlock;
import net.satisfy.hearth_and_timber.core.block.SlidingStableDoorBlock;
import net.satisfy.hearth_and_timber.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class SlidingDoorBlockEntity extends BlockEntity {
    private static final Set<String> WOODS = Set.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "crimson", "warped");
    private static final float ACCELERATION = 0.005f;
    private static final float MAX_SPEED = 0.042f;
    private static final float RESTITUTION = 0.28f;
    private static final float BOUNCE_MIN = 0.01f;
    private static final float IMPACT_MIN = 0.006f;
    private static final float JOLT = 0.35f;
    private static final int JOINTS = 4;
    private static final double DOOR_DEPTH = 0.40625;
    private static final double DOOR_HALF_THICKNESS = 0.09375;
    private boolean open;
    private float progress;
    private float previousProgress;
    private float velocity;
    private boolean synced;
    private String wood = "spruce";
    private boolean reinforced;
    private boolean skipDrops;

    public SlidingDoorBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.SLIDING_DOOR_BLOCK_ENTITY.get(), pos, state);
    }

    public void skipDrops() {
        skipDrops = true;
    }

    public boolean shouldDrop() {
        return !skipDrops;
    }

    public boolean isReinforced() {
        return reinforced;
    }

    public void setReinforced(boolean value) {
        if (this.reinforced != value) {
            this.reinforced = value;
            setChanged();
            if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public void setOpen(boolean value, boolean playSound) {
        if (open == value) return;
        open = value;
        if (playSound && level instanceof ServerLevel server) {
            float volume = 0.55f + server.random.nextFloat() * 0.2f;
            float pitch = 0.5f + server.random.nextFloat() * 0.12f;
            server.playSound(null, worldPosition, value ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.BLOCKS, volume, pitch);
            if (reinforced) server.playSound(null, worldPosition, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.35f, 0.6f + server.random.nextFloat() * 0.1f);
        }
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public static void tick(Level level, BlockPos position, BlockState state, SlidingDoorBlockEntity be) {
        be.previousProgress = be.progress;
        float target = be.open ? 1f : 0f;
        if (be.progress == target && be.velocity == 0f) return;
        float direction = be.open ? 1f : -1f;
        float speedMultiplier = (float) PlatformHelper.getSlidingDoorSpeedMultiplier();
        float maxSpeed = MAX_SPEED * speedMultiplier;
        be.velocity += direction * ACCELERATION * speedMultiplier;
        be.velocity = Math.max(-maxSpeed, Math.min(maxSpeed, be.velocity));
        be.progress += be.velocity * (1f - JOLT * railBump(be.progress));
        float impact = 0f;
        if (be.progress >= 1f) {
            be.progress = 1f;
            if (be.velocity > 0f) {
                impact = be.velocity;
                be.velocity = be.velocity > BOUNCE_MIN ? -be.velocity * RESTITUTION : 0f;
            }
        } else if (be.progress <= 0f) {
            be.progress = 0f;
            if (be.velocity < 0f) {
                impact = -be.velocity;
                be.velocity = -be.velocity > BOUNCE_MIN ? -be.velocity * RESTITUTION : 0f;
            }
        }
        if (be.progress == target && Math.abs(be.velocity) < ACCELERATION) be.velocity = 0f;
        be.setChanged();
        if (!(level instanceof ServerLevel server)) return;
        float speed = Math.abs(be.velocity);
        if (impact > IMPACT_MIN) be.playImpact(server, state, impact, be.progress >= 1f);
        if (crossedJoint(be.previousProgress, be.progress) && speed > 0.015f) {
            server.playSound(null, position, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.2f + speed * 4f, 0.55f + server.random.nextFloat() * 0.1f);
        }
        if (speed > 0.012f && (server.getGameTime() % 5L) == 0L) {
            float ratio = speed / maxSpeed;
            server.playSound(null, position, SoundEvents.WOOD_STEP, SoundSource.BLOCKS, 0.12f + 0.22f * ratio, 0.5f + 0.2f * ratio);
            if (be.reinforced) server.playSound(null, position, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 0.08f + 0.12f * ratio, 0.6f);
        }
        if (speed > 0.015f && (server.getGameTime() & 3L) == 0L) be.spawnFloorDust(server, state);
    }

    private static float railBump(float progress) {
        float wave = (float) Math.abs(Math.sin(progress * Math.PI * JOINTS));
        float squared = wave * wave;
        float fourth = squared * squared;
        return fourth * fourth * fourth;
    }

    private static boolean crossedJoint(float from, float to) {
        return Math.floor(from * JOINTS + 0.5f) != Math.floor(to * JOINTS + 0.5f);
    }

    private static int doorWidth(BlockState state) {
        return state.getBlock() instanceof SlidingStableDoorBlock ? 1 : 2;
    }

    private static int doorHeight(BlockState state) {
        return state.getBlock() instanceof SlidingBarnDoorBlock ? 3 : 2;
    }

    public static float maxDistance(BlockState state) {
        return state.getBlock() instanceof SlidingStableDoorBlock ? 13f / 16f : 26f / 16f;
    }


    private double[] doorPoint(BlockState state, float slide, double lateralShift, double height) {
        Direction facing = getFacing(state);
        Direction lateral = isRightHinge(state) ? facing.getClockWise() : facing.getCounterClockWise();
        double distance = slide * maxDistance(state);
        double along = doorWidth(state) / 2.0 - 0.5 + distance + lateralShift;
        double forward = DOOR_DEPTH + distance / 16.0;
        double x = worldPosition.getX() + 0.5 + lateral.getStepX() * along + facing.getStepX() * forward;
        double z = worldPosition.getZ() + 0.5 + lateral.getStepZ() * along + facing.getStepZ() * forward;
        return new double[]{x, worldPosition.getY() + height, z};
    }

    private static double[] spread(BlockState state, double along) {
        Direction facing = getFacing(state);
        double x = facing.getAxis() == Direction.Axis.X ? DOOR_HALF_THICKNESS / 2.0 : along;
        double z = facing.getAxis() == Direction.Axis.Z ? DOOR_HALF_THICKNESS / 2.0 : along;
        return new double[]{x, z};
    }

    private BlockState planks() {
        Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(wood + "_planks"));
        return block == Blocks.AIR ? Blocks.OAK_PLANKS.defaultBlockState() : block.defaultBlockState();
    }

    private void spawnFloorDust(ServerLevel server, BlockState state) {
        double[] point = doorPoint(state, progress, 0.0, 0.02);
        BlockState floor = server.getBlockState(BlockPos.containing(point[0], point[1] - 0.5, point[2]));
        if (floor.isAir()) return;
        double[] spread = spread(state, doorWidth(state) * 0.25);
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, floor), point[0], point[1], point[2], 3, spread[0], 0.0, spread[1], 0.0);
    }

    private void playImpact(ServerLevel server, BlockState state, float impact, boolean opened) {
        float ratio = Math.min(1f, impact / MAX_SPEED);
        server.playSound(null, worldPosition, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.BLOCKS, 0.1f + 0.3f * ratio, 0.6f + server.random.nextFloat() * 0.15f);
        server.playSound(null, worldPosition, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.3f + 0.5f * ratio, 0.55f + server.random.nextFloat() * 0.1f);
        if (reinforced) server.playSound(null, worldPosition, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.4f * ratio, 0.7f);
        if (ratio < 0.3f) return;
        int height = doorHeight(state);
        double edge = (opened ? 1 : -1) * doorWidth(state) / 2.0;
        double[] side = doorPoint(state, progress, edge, height / 2.0);
        double[] edgeSpread = spread(state, 0.02);
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, planks()), side[0], side[1], side[2], (int) (4 + 8 * ratio), edgeSpread[0], height * 0.3, edgeSpread[1], 0.0);
        double[] rail = doorPoint(state, progress, 0.0, height - 0.05);
        double[] spread = spread(state, doorWidth(state) * 0.35);
        server.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, planks()), rail[0], rail[1], rail[2], (int) (3 + 6 * ratio), spread[0], 0.0, spread[1], 0.0);
    }

    private static Direction getFacing(BlockState state) {
        Block b = state.getBlock();
        if (b instanceof SlidingBarnDoorBlock) return state.getValue(SlidingBarnDoorBlock.FACING);
        if (b instanceof SlidingHayloftDoorBlock) return state.getValue(SlidingHayloftDoorBlock.FACING);
        if (b instanceof SlidingStableDoorBlock) return state.getValue(SlidingStableDoorBlock.FACING);
        return Direction.NORTH;
    }
    private static boolean isRightHinge(BlockState state) {
        Block b = state.getBlock();
        if (b instanceof SlidingBarnDoorBlock) {
            SlidingBarnDoorBlock.HingeSide h = state.getValue(SlidingBarnDoorBlock.HINGE);
            return h == SlidingBarnDoorBlock.HingeSide.RIGHT;
        }
        if (b instanceof SlidingHayloftDoorBlock) {
            SlidingHayloftDoorBlock.HingeSide h = state.getValue(SlidingHayloftDoorBlock.HINGE);
            return h == SlidingHayloftDoorBlock.HingeSide.RIGHT;
        }
        if (b instanceof SlidingStableDoorBlock) {
            SlidingStableDoorBlock.HingeSide h = state.getValue(SlidingStableDoorBlock.HINGE);
            return h == SlidingStableDoorBlock.HingeSide.RIGHT;
        }
        return false;
    }

    public float getSlide(float partialTick) {
        return previousProgress + (progress - previousProgress) * partialTick;
    }

    public String getWood() {
        return wood;
    }

    public void setWood(String value) {
        if (value != null && !value.isEmpty() && !value.equals(this.wood)) {
            this.wood = value;
            setChanged();
            if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        open = tag.getBoolean("open");
        if (!synced || level == null || !level.isClientSide) {
            progress = tag.contains("progress") ? tag.getFloat("progress") : (open ? 1f : 0f);
            previousProgress = progress;
            velocity = tag.getFloat("velocity");
            synced = true;
        }
        if (tag.contains("wood")) wood = WOODS.contains(tag.getString("wood")) ? tag.getString("wood") : "spruce";
        reinforced = tag.getBoolean("reinforced");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putBoolean("open", open);
        tag.putFloat("progress", progress);
        tag.putFloat("velocity", velocity);
        tag.putString("wood", wood);
        tag.putBoolean("reinforced", reinforced);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return saveWithoutMetadata(provider);
    }
}
