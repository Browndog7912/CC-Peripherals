package com.example.ccperipherals.network;

import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.block.ComputerSliderBlockEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(SET_VALUE, (server, player, handler, buf, sender) -> {
            // Read here, on the network thread; the buffer is gone by the time the server thread runs.
            BlockPos pos = buf.readBlockPos();
            int value = buf.readVarInt();
            server.execute(() -> {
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
            });
        });
    }
}
