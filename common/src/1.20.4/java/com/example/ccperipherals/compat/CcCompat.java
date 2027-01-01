package com.example.ccperipherals.compat;

import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.peripheral.ChatBoxPeripheral;
import com.example.ccperipherals.peripheral.Locator;
import com.example.ccperipherals.peripheral.WeatherSensorPeripheral;
import com.example.ccperipherals.pocket.PeripheralPocketUpgrade;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.UpgradeSerialiser;
import dan200.computercraft.shared.computer.core.ServerComputer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/** The parts of CC: Tweaked that differ between Minecraft versions. */
public final class CcCompat {
    private CcCompat() {
    }

    public static void keyDown(ServerComputer computer, int key, boolean repeat) {
        computer.keyDown(key, repeat);
    }

    public static void keyUp(ServerComputer computer, int key) {
        computer.keyUp(key);
    }

    /**
     * Pocket computer upgrades. Craft a pocket computer or tablet with the Chat Box or Weather Sensor
     * item to get an upgraded one; the peripheral then appears on its "back" side.
     * The upgrades themselves are defined in data/ccperipherals/computercraft/pocket_upgrades/.
     */
    public static void registerPocketUpgrades() {
        Registry<UpgradeSerialiser<? extends IPocketUpgrade>> registry = serialisers();

        Registry.register(registry, CCPeripherals.id("chat_box"),
            UpgradeSerialiser.<PeripheralPocketUpgrade>simpleWithCustomItem((upgradeId, stack) ->
                new PeripheralPocketUpgrade(upgradeId, stack, access -> new ChatBoxPeripheral(Locator.ofPocket(access)))));

        Registry.register(registry, CCPeripherals.id("weather_sensor"),
            UpgradeSerialiser.<PeripheralPocketUpgrade>simpleWithCustomItem((upgradeId, stack) ->
                new PeripheralPocketUpgrade(upgradeId, stack, access -> new WeatherSensorPeripheral(Locator.ofPocket(access)))));
    }

    /** CC: Tweaked's registry of pocket upgrade serialisers, which it creates before this mod loads. */
    @SuppressWarnings("unchecked")
    private static Registry<UpgradeSerialiser<? extends IPocketUpgrade>> serialisers() {
        Identifier registryId = IPocketUpgrade.serialiserRegistryKey().getValue();
        Object registry = Registries.REGISTRIES.get(registryId);
        if (registry == null) {
            throw new IllegalStateException("CC: Tweaked's pocket upgrade serialiser registry (" + registryId
                + ") was not found. Is CC: Tweaked installed?");
        }
        return (Registry<UpgradeSerialiser<? extends IPocketUpgrade>>) registry;
    }
}
