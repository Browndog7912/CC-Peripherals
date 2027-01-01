package com.example.ccperipherals.network;

import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.block.ComputerSliderBlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The message a client sends when a player moves a slider: the block's position, then the new value. */
public final class SliderNetworking {
    public static final Identifier SET_VALUE = CCPeripherals.id("slider_set");
    /** How far away a player can be and still use a slider, in blocks. */
    public static final double REACH = 8.0;

    private SliderNetworking() {
    }

    /** Call on the server thread. */
    public static void handle(ServerPlayerEntity player, BlockPos pos, int value) {
        // Never trust the client: it may only change a slider it could really be using.
        World world = player.getWorld();
        if (player.isSpectator()
            || player.squaredDistanceTo(Vec3d.ofCenter(pos)) > REACH * REACH
            || !world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)
            || !world.canPlayerModifyAt(player, pos)) return;
        if (world.getBlockEntity(pos) instanceof ComputerSliderBlockEntity slider
            && slider.getRange().setValue(value)) {
            slider.changed();
            slider.getPeripheral().onMove(player);
        }
    }
}
