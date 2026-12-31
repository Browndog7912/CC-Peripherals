package com.example.ccperipherals.platform;

import dan200.computercraft.api.peripheral.IPeripheral;

/** A block entity that CC: Tweaked computers can use as a peripheral. */
public interface PeripheralBlockEntity {
    IPeripheral getPeripheral();
}
