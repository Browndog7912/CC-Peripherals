package com.example.ccperipherals.client;

import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.block.ComputerSliderBlock;
import com.example.ccperipherals.block.JoystickBlock;
import com.example.ccperipherals.remote.RemoteItem;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

public class CCPeripheralsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRendererFactories.register(CCPeripherals.AIR_CONDITIONER_ENTITY, AirConditionerRenderer::new);
        BlockEntityRendererFactories.register(CCPeripherals.THERMOSTAT_ENTITY, ThermostatRenderer::new);
        TabletClient.register();
        RemoteItem.screenOpener = id -> MinecraftClient.getInstance().setScreen(new RemoteScreen(id));
        JoystickBlock.screenOpener = pos -> MinecraftClient.getInstance().setScreen(new JoystickScreen(pos));
        ComputerSliderBlock.screenOpener = pos -> MinecraftClient.getInstance().setScreen(new SliderScreen(pos));
    }
}
