package com.example.ccperipherals.network;

import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.compat.CcCompat;
import com.example.ccperipherals.remote.RemoteItem;
import com.example.ccperipherals.remote.RemoteKeys;
import dan200.computercraft.shared.computer.core.ServerComputer;
import dan200.computercraft.shared.computer.core.ServerContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/** The message a client sends when a key on the remote goes down or up: the key code, then down?, then repeat?. */
public final class RemoteNetworking {
    public static final Identifier KEY = CCPeripherals.id("remote_key");

    private RemoteNetworking() {
    }

    /** Call on the server thread. */
    public static void handle(ServerPlayerEntity player, int key, boolean down, boolean repeat) {
        if (!RemoteKeys.isAllowed(key)) return; // Never trust the client to send only these keys.
        // Only a player really holding a linked remote can send keys, and only to its computer.
        int id = RemoteItem.heldComputerId(player);
        if (id < 0) return;
        ServerComputer computer = find(player.getServer(), id);
        if (computer == null) return; // Not loaded.
        if (down) CcCompat.keyDown(computer, key, repeat);
        else CcCompat.keyUp(computer, key);
    }

    private static ServerComputer find(MinecraftServer server, int id) {
        for (ServerComputer computer : ServerContext.get(server).registry().getComputers()) {
            if (computer.getID() == id) return computer;
        }
        return null;
    }
}
