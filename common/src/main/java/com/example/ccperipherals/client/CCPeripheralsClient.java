package com.example.ccperipherals.client;

import com.example.ccperipherals.block.ComputerSliderBlock;
import com.example.ccperipherals.block.JoystickBlock;
import com.example.ccperipherals.remote.RemoteItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Client setup shared by every loader. The loader also calls {@link #tick} and {@link #drawHud}. */
public final class CCPeripheralsClient {
    static ClientNetwork network;

    private CCPeripheralsClient() {
    }

    public static void init(ClientNetwork loaderNetwork) {
        network = loaderNetwork;
        RemoteItem.clientHandler = RemoteBackground::onUse;
        JoystickBlock.screenOpener = pos -> MinecraftClient.getInstance().setScreen(new JoystickScreen(pos));
        ComputerSliderBlock.screenOpener = pos -> MinecraftClient.getInstance().setScreen(new SliderScreen(pos));
    }

    /** Call at the end of each client tick. */
    public static void tick(MinecraftClient client) {
        RemoteBackground.tick(client);
    }

    /** Call when the HUD is drawn. */
    public static void drawHud(DrawContext context) {
        RemoteBackground.drawHud(context);
    }
}
