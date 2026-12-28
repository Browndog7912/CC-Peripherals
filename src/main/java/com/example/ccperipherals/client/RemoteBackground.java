package com.example.ccperipherals.client;

import com.example.ccperipherals.network.RemoteNetworking;
import com.example.ccperipherals.remote.RemoteItem;
import com.example.ccperipherals.remote.RemoteKeys;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

import java.util.HashMap;
import java.util.Map;

/**
 * Sending keys with no screen open. Sneak and right-click the remote, or right-click it from the off hand, to turn
 * this on; right-click again to turn it off. While it is on, the remote's keys on your keyboard go to the computer
 * whenever you are playing (not in a menu or chat). It also turns off if you stop holding the remote.
 */
final class RemoteBackground {
    /** Like a keyboard: a held key repeats after this many ticks, then every {@link #REPEAT_TICKS}. */
    private static final int REPEAT_DELAY = 10;
    private static final int REPEAT_TICKS = 2;

    private static boolean active;
    private static int computerId;
    /** The hotbar slot the remote was in. Number keys are for the computer, so they must not move the selection. */
    private static int slot;
    /** Keys currently down, and for how many ticks. */
    private static final Map<Integer, Integer> held = new HashMap<>();

    private RemoteBackground() {
    }

    /** A right-click with a linked remote. Opens the screen, or turns background mode on or off. */
    static void onUse(PlayerEntity user, Hand hand, int id) {
        if (active) {
            stop();
            user.sendMessage(Text.translatable("item.ccperipherals.remote.background_off"), true);
        } else if (user.isSneaking() || hand == Hand.OFF_HAND) {
            active = true;
            computerId = id;
            slot = user.getInventory().selectedSlot;
            user.sendMessage(Text.translatable("item.ccperipherals.remote.background_on", id), true);
        } else {
            MinecraftClient.getInstance().setScreen(new RemoteScreen(id));
        }
    }

    static void tick(MinecraftClient client) {
        if (!active) return;
        if (client.player == null) {
            stop();
            return;
        }
        // The game has already moved the selection if a number key was pressed this tick: put it back, so the
        // player is still holding the remote. Changing slots any other way (scrolling) is still allowed.
        long handle = client.getWindow().getHandle();
        if (client.currentScreen == null && anyDigitDown(handle)) {
            client.player.getInventory().selectedSlot = slot;
        } else {
            slot = client.player.getInventory().selectedSlot;
        }
        if (RemoteItem.heldComputerId(client.player) != computerId) {
            stop();
            return;
        }
        // In a menu or chat, or with the window in the background, keys aren't for the computer.
        if (client.currentScreen != null || !client.isWindowFocused()) {
            releaseAll();
            return;
        }
        long window = handle;
        for (int key : RemoteKeys.ALL) {
            Integer ticks = held.get(key);
            if (InputUtil.isKeyPressed(window, key)) {
                if (ticks == null) {
                    held.put(key, 0);
                    send(key, true, false);
                } else {
                    held.put(key, ticks + 1);
                    if (ticks + 1 >= REPEAT_DELAY && (ticks + 1 - REPEAT_DELAY) % REPEAT_TICKS == 0) send(key, true, true);
                }
            } else if (ticks != null) {
                held.remove(key);
                send(key, false, false);
            }
        }
    }

    private static boolean anyDigitDown(long window) {
        for (int i = 0; i < 10; i++) {
            if (InputUtil.isKeyPressed(window, RemoteKeys.ZERO + i)) return true;
        }
        return false;
    }

    private static void stop() {
        releaseAll();
        active = false;
    }

    private static void releaseAll() {
        for (int key : held.keySet().toArray(new Integer[0])) send(key, false, false);
        held.clear();
    }

    private static void send(int key, boolean down, boolean repeat) {
        if (ClientPlayNetworking.canSend(RemoteNetworking.KEY)) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeVarInt(key);
            buf.writeBoolean(down);
            buf.writeBoolean(repeat);
            ClientPlayNetworking.send(RemoteNetworking.KEY, buf);
        }
    }

    /** A reminder in the corner while keys are going to a computer. */
    static void drawHud(DrawContext context, float tickDelta) {
        if (!active) return;
        MinecraftClient client = MinecraftClient.getInstance();
        context.drawTextWithShadow(client.textRenderer,
            Text.translatable("item.ccperipherals.remote.background_hud", computerId), 6, 6, 0xFFD27A);
    }
}
