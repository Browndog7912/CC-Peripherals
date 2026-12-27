package com.example.ccperipherals.network;

import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.remote.RemoteItem;
import com.example.ccperipherals.remote.RemoteKeys;
import dan200.computercraft.shared.computer.core.ServerComputer;
import dan200.computercraft.shared.computer.core.ServerContext;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;

/** The message a client sends when a key on the remote goes down or up: the key code, then down?, then repeat?. */
public final class RemoteNetworking {
    public static final Identifier KEY = CCPeripherals.id("remote_key");

    private RemoteNetworking() {
    }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(KEY, (server, player, handler, buf, sender) -> {
            int key = buf.readVarInt();
            boolean down = buf.readBoolean();
            boolean repeat = buf.readBoolean();
            if (!RemoteKeys.isAllowed(key)) return; // Never trust the client to send only these keys.
            server.execute(() -> {
                // Only a player really holding a linked remote can send keys, and only to its computer.
                int id = RemoteItem.heldComputerId(player);
                if (id < 0) return;
                ServerComputer computer = find(server, id);
                if (computer == null) return; // Not loaded.
                if (down) computer.keyDown(key, repeat);
                else computer.keyUp(key);
            });
        });
    }

    private static ServerComputer find(MinecraftServer server, int id) {
        for (ServerComputer computer : ServerContext.get(server).registry().getComputers()) {
            if (computer.getID() == id) return computer;
        }
        return null;
    }
}
