package com.example.ccperipherals.peripheral;

import com.example.ccperipherals.block.ComputerSliderBlockEntity;
import com.example.ccperipherals.util.SliderRange;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Peripheral type {@code slider}.
 *
 * <p>Event: {@code slider_change, name, value, username, uuid} when a player moves the slider.
 */
public class SliderPeripheral extends EventPeripheral {
    private final ComputerSliderBlockEntity blockEntity;

    public SliderPeripheral(ComputerSliderBlockEntity blockEntity) {
        this.blockEntity = blockEntity;
    }

    @Override
    public String getType() {
        return "slider";
    }

    @Override
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof SliderPeripheral peripheral && peripheral.blockEntity == blockEntity;
    }

    /** A player moved the slider. */
    public void onMove(ServerPlayerEntity player) {
        sendEvent("slider_change", blockEntity.getRange().value(),
            player.getGameProfile().getName(), player.getUuidAsString());
    }

    @LuaFunction(mainThread = true)
    public final int getValue() {
        return blockEntity.getRange().value();
    }

    @LuaFunction(mainThread = true)
    public final int getMin() {
        return blockEntity.getRange().min();
    }

    @LuaFunction(mainThread = true)
    public final int getMax() {
        return blockEntity.getRange().max();
    }

    /** Values outside the range are moved to the nearest end. */
    @LuaFunction(mainThread = true)
    public final void setValue(int value) {
        if (blockEntity.getRange().setValue(value)) blockEntity.changed();
    }

    @LuaFunction(mainThread = true)
    public final void setMin(int min) throws LuaException {
        setRange(min, blockEntity.getRange().max());
    }

    @LuaFunction(mainThread = true)
    public final void setMax(int max) throws LuaException {
        setRange(blockEntity.getRange().min(), max);
    }

    @LuaFunction(mainThread = true)
    public final void setRange(int min, int max) throws LuaException {
        String problem = SliderRange.problem(min, max);
        if (problem != null) throw new LuaException(problem);
        blockEntity.getRange().setRange(min, max);
        blockEntity.changed();
    }
}
