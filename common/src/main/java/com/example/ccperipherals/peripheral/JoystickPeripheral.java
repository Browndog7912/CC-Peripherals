package com.example.ccperipherals.peripheral;

import com.example.ccperipherals.block.JoystickBlockEntity;
import com.example.ccperipherals.util.JoystickMath;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Peripheral type {@code joystick}. Both axes go from -1 to 1: x is right, y is forward (away from the button side).
 *
 * <p>Events:
 * <ul>
 * <li>{@code joystick_move, name, x, y, username, uuid} when the stick moves. username and uuid are nil when the stick
 *     springs back to centre because nobody is holding it any more.</li>
 * <li>{@code joystick_button, name, down, username, uuid} when the button goes down or up.</li>
 * </ul>
 */
public class JoystickPeripheral extends EventPeripheral {
    private final JoystickBlockEntity blockEntity;

    public JoystickPeripheral(JoystickBlockEntity blockEntity) {
        this.blockEntity = blockEntity;
    }

    @Override
    public String getType() {
        return "joystick";
    }

    @Override
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof JoystickPeripheral peripheral && peripheral.blockEntity == blockEntity;
    }

    public void onMove(int x, int y, @Nullable ServerPlayerEntity player) {
        sendEvent("joystick_move", x / 100.0, y / 100.0,
            player == null ? null : player.getGameProfile().getName(), player == null ? null : player.getUuidAsString());
    }

    public void onButton(boolean down, @Nullable ServerPlayerEntity player) {
        sendEvent("joystick_button", down,
            player == null ? null : player.getGameProfile().getName(), player == null ? null : player.getUuidAsString());
    }

    /** @return -1 (left) to 1 (right). */
    @LuaFunction(mainThread = true)
    public final double getX() {
        return blockEntity.getX() / 100.0;
    }

    /** @return -1 (back) to 1 (forward). */
    @LuaFunction(mainThread = true)
    public final double getY() {
        return blockEntity.getY() / 100.0;
    }

    /** @return a table with x and y. */
    @LuaFunction(mainThread = true)
    public final Map<String, Object> getPosition() {
        Map<String, Object> position = new HashMap<>();
        position.put("x", blockEntity.getX() / 100.0);
        position.put("y", blockEntity.getY() / 100.0);
        return position;
    }

    /** @return how far the stick is pushed, from 0 (upright) to 1 (as far as it goes). */
    @LuaFunction(mainThread = true)
    public final double getMagnitude() {
        return JoystickMath.magnitude(blockEntity.getX(), blockEntity.getY());
    }

    /** @return the direction in degrees, clockwise from forward: 0 forward, 90 right, 180 back, 270 left. */
    @LuaFunction(mainThread = true)
    public final double getAngle() {
        return JoystickMath.angle(blockEntity.getX(), blockEntity.getY());
    }

    @LuaFunction(mainThread = true)
    public final boolean isCentered() {
        return blockEntity.getX() == 0 && blockEntity.getY() == 0;
    }

    @LuaFunction(mainThread = true)
    public final boolean isButtonDown() {
        return blockEntity.isButtonDown();
    }
}
