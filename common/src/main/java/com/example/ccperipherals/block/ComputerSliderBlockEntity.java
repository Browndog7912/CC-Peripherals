package com.example.ccperipherals.block;

import com.example.ccperipherals.platform.PeripheralBlockEntity;
import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.peripheral.SliderPeripheral;
import com.example.ccperipherals.util.SliderRange;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;

/** Holds the slider's range and value. They are saved with the world and sent to clients for the screen. */
public class ComputerSliderBlockEntity extends BlockEntity implements PeripheralBlockEntity {
    private final SliderPeripheral peripheral = new SliderPeripheral(this);
    private final SliderRange range = new SliderRange();

    public ComputerSliderBlockEntity(BlockPos pos, BlockState state) {
        super(CCPeripherals.COMPUTER_SLIDER_ENTITY, pos, state);
    }

    public SliderPeripheral getPeripheral() {
        return peripheral;
    }

    public SliderRange getRange() {
        return range;
    }

    /** Save the new numbers and send them to nearby players. Call on the server after changing the range. */
    public void changed() {
        markDirty();
        if (world != null) world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Min", range.min());
        nbt.putInt("Max", range.max());
        nbt.putInt("Value", range.value());
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        int min = nbt.getInt("Min");
        int max = nbt.getInt("Max");
        if (SliderRange.problem(min, max) == null) range.setRange(min, max);
        range.setValue(nbt.getInt("Value"));
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        return createNbt();
    }
}
