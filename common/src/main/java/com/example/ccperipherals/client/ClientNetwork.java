package com.example.ccperipherals.client;

import net.minecraft.util.math.BlockPos;

/** Messages from the client to the server. Each loader implements this. */
public interface ClientNetwork {
    void sendJoystick(BlockPos pos, int x, int y, boolean button);

    void sendSlider(BlockPos pos, int value);

    boolean canSendRemoteKey();

    void sendRemoteKey(int key, boolean down, boolean repeat);
}
