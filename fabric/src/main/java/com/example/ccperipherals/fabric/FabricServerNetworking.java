package com.example.ccperipherals.fabric;

import com.example.ccperipherals.network.JoystickNetworking;
import com.example.ccperipherals.network.RemoteNetworking;
import com.example.ccperipherals.network.SliderNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.math.BlockPos;

/** Reads packets on the network thread (the buffer is gone afterwards), then acts on the server thread. */
final class FabricServerNetworking {
    private FabricServerNetworking() {
    }

    static void register() {
        ServerPlayNetworking.registerGlobalReceiver(JoystickNetworking.SET, (server, player, handler, buf, sender) -> {
            BlockPos pos = buf.readBlockPos();
            int x = buf.readInt();
            int y = buf.readInt();
            boolean button = buf.readBoolean();
            server.execute(() -> JoystickNetworking.handle(player, pos, x, y, button));
        });
        ServerPlayNetworking.registerGlobalReceiver(SliderNetworking.SET_VALUE, (server, player, handler, buf, sender) -> {
            BlockPos pos = buf.readBlockPos();
            int value = buf.readVarInt();
            server.execute(() -> SliderNetworking.handle(player, pos, value));
        });
        ServerPlayNetworking.registerGlobalReceiver(RemoteNetworking.KEY, (server, player, handler, buf, sender) -> {
            int key = buf.readVarInt();
            boolean down = buf.readBoolean();
            boolean repeat = buf.readBoolean();
            server.execute(() -> RemoteNetworking.handle(player, key, down, repeat));
        });
    }
}
