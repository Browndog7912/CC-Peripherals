package com.example.ccperipherals.block;

import com.example.ccperipherals.platform.PeripheralBlockEntity;
import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.peripheral.JoystickPeripheral;
import com.example.ccperipherals.util.JoystickMath;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Holds where the stick is and whether the button is down. A screen keeps sending its position while a player
 * holds the stick; if the messages stop (the player left, or the game crashed) the stick springs back to centre.
 */
public class JoystickBlockEntity extends BlockEntity implements PeripheralBlockEntity {
    /** Ticks without a message after which the stick is let go. The screen sends one about every 10 ticks. */
    private static final int HOLD_TIMEOUT = 30;

    private final JoystickPeripheral peripheral = new JoystickPeripheral(this);
    private int x;
    private int y;
    private boolean button;
    private long lastUpdate;

    public JoystickBlockEntity(BlockPos pos, BlockState state) {
        super(CCPeripherals.JOYSTICK_ENTITY, pos, state);
    }

    public JoystickPeripheral getPeripheral() {
        return peripheral;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isButtonDown() {
        return button;
    }

    /** Set where the stick is and whether the button is down. Call on the server. {@code player} is null for a spring back. */
    public void update(int newX, int newY, boolean newButton, @Nullable ServerPlayerEntity player) {
        World world = getWorld();
        if (world == null) return;
        int[] limited = JoystickMath.limit(newX, newY);
        boolean moved = limited[0] != x || limited[1] != y;
        boolean buttonChanged = newButton != button;
        x = limited[0];
        y = limited[1];
        button = newButton;
        lastUpdate = world.getTime();

        if (moved || buttonChanged) {
            markDirty();
            BlockState state = getCachedState();
            BlockState tilted = state.with(JoystickBlock.TILT_X, JoystickMath.lean(x)).with(JoystickBlock.TILT_Z, JoystickMath.lean(y));
            if (tilted != state) world.setBlockState(pos, tilted, Block.NOTIFY_ALL);
            if (moved) peripheral.onMove(x, y, player);
            if (buttonChanged) peripheral.onButton(button, player);
        }
        if ((x != 0 || y != 0 || button) && !world.getBlockTickScheduler().isQueued(pos, getCachedState().getBlock())) {
            world.scheduleBlockTick(pos, getCachedState().getBlock(), HOLD_TIMEOUT);
        }
    }

    /** Called by the block's scheduled tick. */
    public void checkHeld() {
        World world = getWorld();
        if (world == null || (x == 0 && y == 0 && !button)) return;
        long quiet = world.getTime() - lastUpdate;
        if (quiet >= HOLD_TIMEOUT) {
            update(0, 0, false, null);
        } else {
            world.scheduleBlockTick(pos, getCachedState().getBlock(), (int) (HOLD_TIMEOUT - quiet));
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("X", x);
        nbt.putInt("Y", y);
        nbt.putBoolean("Button", button);
        nbt.putLong("Last", lastUpdate);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        int[] limited = JoystickMath.limit(nbt.getInt("X"), nbt.getInt("Y"));
        x = limited[0];
        y = limited[1];
        button = nbt.getBoolean("Button");
        lastUpdate = nbt.getLong("Last");
    }
}
