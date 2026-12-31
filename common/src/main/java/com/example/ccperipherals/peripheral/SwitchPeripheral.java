package com.example.ccperipherals.peripheral;

import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.block.ComputerSwitchBlock;
import com.example.ccperipherals.block.ComputerSwitchBlockEntity;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Peripheral type {@code switch}.
 *
 * <p>Event: {@code switch_toggle, name, on, username, uuid} when a player flips the switch.
 */
public class SwitchPeripheral extends EventPeripheral {
    private final ComputerSwitchBlockEntity blockEntity;

    public SwitchPeripheral(ComputerSwitchBlockEntity blockEntity) {
        this.blockEntity = blockEntity;
    }

    @Override
    public String getType() {
        return "switch";
    }

    @Override
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof SwitchPeripheral peripheral && peripheral.blockEntity == blockEntity;
    }

    /** A player flipped the switch. */
    public void onFlip(boolean on, ServerPlayerEntity player) {
        sendEvent("switch_toggle", on, player.getGameProfile().getName(), player.getUuidAsString());
    }

    private BlockState state() throws LuaException {
        World world = blockEntity.getWorld();
        if (world != null) {
            BlockState state = world.getBlockState(blockEntity.getPos());
            if (state.isOf(CCPeripherals.COMPUTER_SWITCH)) return state;
        }
        throw new LuaException("Switch is not in a loaded world");
    }

    @LuaFunction(mainThread = true)
    public final boolean isOn() throws LuaException {
        return state().get(ComputerSwitchBlock.ON);
    }

    @LuaFunction(mainThread = true)
    public final void setOn(boolean on) throws LuaException {
        BlockState state = state();
        ComputerSwitchBlock.set(blockEntity.getWorld(), blockEntity.getPos(), state, on);
    }

    /** @return the new state. */
    @LuaFunction(mainThread = true)
    public final boolean toggle() throws LuaException {
        boolean on = !isOn();
        setOn(on);
        return on;
    }
}
