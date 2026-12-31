package com.example.ccperipherals.block;

import com.example.ccperipherals.platform.PeripheralBlockEntity;
import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.peripheral.SwitchPeripheral;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/** Gives the switch its peripheral. Whether it is on is stored in the block state. */
public class ComputerSwitchBlockEntity extends BlockEntity implements PeripheralBlockEntity {
    private final SwitchPeripheral peripheral = new SwitchPeripheral(this);

    public ComputerSwitchBlockEntity(BlockPos pos, BlockState state) {
        super(CCPeripherals.COMPUTER_SWITCH_ENTITY, pos, state);
    }

    public SwitchPeripheral getPeripheral() {
        return peripheral;
    }
}
