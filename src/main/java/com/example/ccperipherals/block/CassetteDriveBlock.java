package com.example.ccperipherals.block;

import com.example.ccperipherals.tape.TapeNbt;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * The tape slot is on the front. Right-click with a cassette tape to insert it; right-click with an empty hand to take it back out.
 * Computers use the inserted tape through the {@code tape_drive} peripheral.
 */
public class CassetteDriveBlock extends Block implements BlockEntityProvider {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final BooleanProperty HAS_TAPE = BooleanProperty.of("has_tape");

    public CassetteDriveBlock() {
        super(FabricBlockSettings.create()
            .mapColor(MapColor.STONE_GRAY)
            .strength(2.0f, 6.0f)
            .sounds(BlockSoundGroup.STONE));
        setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH).with(HAS_TAPE, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, HAS_TAPE);
    }

    /** The front (the tape slot) points back at the player who placed the block. */
    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        return getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ItemStack held = player.getStackInHand(hand);

        // Nothing to do for an empty hand on an empty drive: let the other hand try.
        if (!state.get(HAS_TAPE) && !TapeNbt.isTape(held)) return ActionResult.PASS;
        if (world.isClient) return ActionResult.SUCCESS;

        if (!(world.getBlockEntity(pos) instanceof CassetteDriveBlockEntity drive)) return ActionResult.PASS;

        if (drive.hasTape()) {
            if (held.isEmpty()) player.getInventory().offerOrDrop(drive.removeTape());
        } else if (drive.insertTape(held.copyWithCount(1))) {
            if (!player.getAbilities().creativeMode) held.decrement(1);
        }
        return ActionResult.SUCCESS;
    }

    /** Give back the inserted tape when the drive is broken. */
    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock()) && world.getBlockEntity(pos) instanceof CassetteDriveBlockEntity drive
            && drive.hasTape()) {
            ItemScatterer.spawn(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drive.takeTapeSilently());
        }
        super.onStateReplaced(state, world, pos, newState, moved);
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new CassetteDriveBlockEntity(pos, state);
    }
}
