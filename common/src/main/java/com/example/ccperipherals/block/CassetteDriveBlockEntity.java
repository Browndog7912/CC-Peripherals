package com.example.ccperipherals.block;

import com.example.ccperipherals.platform.PeripheralBlockEntity;
import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.peripheral.CassetteDrivePeripheral;
import com.example.ccperipherals.tape.TapeNbt;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;

public class CassetteDriveBlockEntity extends BlockEntity implements PeripheralBlockEntity {
    private ItemStack tape = ItemStack.EMPTY;
    private final CassetteDrivePeripheral peripheral = new CassetteDrivePeripheral(this);

    public CassetteDriveBlockEntity(BlockPos pos, BlockState state) {
        super(CCPeripherals.CASSETTE_DRIVE_ENTITY, pos, state);
    }

    public CassetteDrivePeripheral getPeripheral() {
        return peripheral;
    }

    public boolean hasTape() {
        return !tape.isEmpty();
    }

    /** The tape in the drive (the live stack, so changes to its data are kept), or empty. */
    public ItemStack getTape() {
        return tape;
    }

    /** Called after the tape's recording, head or label has been changed. */
    public void tapeChanged() {
        markDirty();
    }

    /** Insert one tape. Returns false if the drive is full or the stack is not a tape. */
    public boolean insertTape(ItemStack single) {
        if (hasTape() || !TapeNbt.isTape(single)) return false;

        TapeNbt.ensureId(single);
        tape = single;
        markDirty();
        setHasTapeState(true);
        click(1.4f);
        peripheral.fireEvent("tape_inserted", tape);
        return true;
    }

    /** Take the tape out (player or computer eject). Returns the tape, or empty if there was none. */
    public ItemStack removeTape() {
        if (!hasTape()) return ItemStack.EMPTY;

        ItemStack out = tape;
        tape = ItemStack.EMPTY;
        markDirty();
        setHasTapeState(false);
        click(1.0f);
        peripheral.fireEvent("tape_removed", out);
        return out;
    }

    /** Take the tape without events or block state changes, for when the block is being broken. */
    public ItemStack takeTapeSilently() {
        ItemStack out = tape;
        tape = ItemStack.EMPTY;
        return out;
    }

    private void click(float pitch) {
        if (world != null && !world.isClient) {
            world.playSound(null, pos, SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE, SoundCategory.BLOCKS, 0.5f, pitch);
        }
    }

    private void setHasTapeState(boolean value) {
        if (world == null || world.isClient) return;
        BlockState current = world.getBlockState(pos);
        if (current.isOf(CCPeripherals.CASSETTE_DRIVE)) {
            world.setBlockState(pos, current.with(CassetteDriveBlock.HAS_TAPE, value), Block.NOTIFY_ALL);
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        if (hasTape()) nbt.put("Tape", tape.writeNbt(new NbtCompound()));
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        tape = nbt.contains("Tape") ? ItemStack.fromNbt(nbt.getCompound("Tape")) : ItemStack.EMPTY;
    }
}
