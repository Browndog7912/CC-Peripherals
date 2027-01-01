package com.example.ccperipherals.network;

import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.block.JoystickBlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What a client sends while holding a joystick: the block's position, x (-100..100), y (-100..100), button down. */
public final class JoystickNetworking {
    public static final Identifier SET = CCPeripherals.id("joystick_set");
    /** How far away a player can be and still use a joystick, in blocks. */
    public static final double REACH = 8.0;

    private JoystickNetworking() {
    }

    /** Call on the server thread. */
    public static void handle(ServerPlayerEntity player, BlockPos pos, int x, int y, boolean button) {
        // Never trust the client: it may only move a joystick it could really be using.
        World world = player.getWorld();
        if (player.isSpectator()
            || player.squaredDistanceTo(Vec3d.ofCenter(pos)) > REACH * REACH
            || !world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)
            || !world.canPlayerModifyAt(player, pos)) return;
        if (world.getBlockEntity(pos) instanceof JoystickBlockEntity joystick) {
            joystick.update(x, y, button, player); // Out-of-range numbers are limited in here.
        }
    }
}
