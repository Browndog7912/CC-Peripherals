package com.example.ccperipherals.client;

import com.example.ccperipherals.CCPeripherals;
import dan200.computercraft.client.pocket.ClientPocketComputers;
import dan200.computercraft.client.pocket.PocketComputerData;
import dan200.computercraft.shared.common.IColouredItem;
import dan200.computercraft.shared.computer.core.ComputerState;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.item.ModelPredicateProviderRegistry;

/**
 * Keeps the tablet's inventory icon in step with its computer. The screen in your hand and the full screen GUI
 * need nothing here: CC: Tweaked draws those for any pocket computer item, at whatever size its terminal is.
 */
final class TabletClient {
    private static final int LIGHT_OFF = 0x111111;

    private TabletClient() {
    }

    static void register() {
        // 0 = off, 0.5 = on, 1 = blinking. Minecraft clamps these values to 0-1.
        ModelPredicateProviderRegistry.register(CCPeripherals.TABLET, CCPeripherals.id("state"),
            (stack, world, entity, seed) -> {
                PocketComputerData computer = ClientPocketComputers.get(stack);
                ComputerState state = computer == null ? ComputerState.OFF : computer.getState();
                return state.ordinal() / 2.0f;
            });
        ModelPredicateProviderRegistry.register(CCPeripherals.TABLET, CCPeripherals.id("coloured"),
            (stack, world, entity, seed) -> IColouredItem.getColourBasic(stack) == -1 ? 0.0f : 1.0f);

        ColorProviderRegistry.ITEM.register((stack, layer) -> switch (layer) {
            case 1 -> IColouredItem.getColourBasic(stack); // Frame: -1 (not dyed) leaves the texture as it is
            case 2 -> { // Modem light
                PocketComputerData computer = ClientPocketComputers.get(stack);
                yield computer == null || computer.getLightState() == -1 ? LIGHT_OFF : computer.getLightState();
            }
            default -> 0xFFFFFF;
        }, CCPeripherals.TABLET);
    }
}
