package com.example.ccperipherals.block;

import com.example.ccperipherals.platform.PeripheralBlockEntity;
import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.peripheral.NfcScannerPeripheral;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

public class NfcScannerBlockEntity extends BlockEntity implements PeripheralBlockEntity {
    private final NfcScannerPeripheral peripheral = new NfcScannerPeripheral(this);

    public NfcScannerBlockEntity(BlockPos pos, BlockState state) {
        super(CCPeripherals.NFC_SCANNER_ENTITY, pos, state);
    }

    public NfcScannerPeripheral getPeripheral() {
        return peripheral;
    }
}
