package com.example.ccperipherals.fabric;

import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.client.AirConditionerRenderer;
import com.example.ccperipherals.client.CCPeripheralsClient;
import com.example.ccperipherals.client.ClientNetwork;
import com.example.ccperipherals.client.TabletClient;
import com.example.ccperipherals.client.ThermostatRenderer;
import com.example.ccperipherals.network.JoystickNetworking;
import com.example.ccperipherals.network.RemoteNetworking;
import com.example.ccperipherals.network.SliderNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.BlockPos;

public class CCPeripheralsFabricClient implements ClientModInitializer, ClientNetwork {
    @Override
    public void onInitializeClient() {
        CCPeripheralsClient.init(this);
        BlockEntityRendererFactories.register(CCPeripherals.AIR_CONDITIONER_ENTITY, AirConditionerRenderer::new);
        BlockEntityRendererFactories.register(CCPeripherals.THERMOSTAT_ENTITY, ThermostatRenderer::new);
        ModelPredicateProviderRegistry.register(CCPeripherals.TABLET, CCPeripherals.id("state"),
            (stack, world, entity, seed) -> TabletClient.state(stack));
        ModelPredicateProviderRegistry.register(CCPeripherals.TABLET, CCPeripherals.id("coloured"),
            (stack, world, entity, seed) -> TabletClient.coloured(stack));
        ColorProviderRegistry.ITEM.register(TabletClient::tint, CCPeripherals.TABLET);
        ClientTickEvents.END_CLIENT_TICK.register(CCPeripheralsClient::tick);
        HudRenderCallback.EVENT.register((context, tickDelta) -> CCPeripheralsClient.drawHud(context));
    }

    @Override
    public void sendJoystick(BlockPos pos, int x, int y, boolean button) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeBoolean(button);
        ClientPlayNetworking.send(JoystickNetworking.SET, buf);
    }

    @Override
    public void sendSlider(BlockPos pos, int value) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        buf.writeVarInt(value);
        ClientPlayNetworking.send(SliderNetworking.SET_VALUE, buf);
    }

    @Override
    public boolean canSendRemoteKey() {
        return ClientPlayNetworking.canSend(RemoteNetworking.KEY);
    }

    @Override
    public void sendRemoteKey(int key, boolean down, boolean repeat) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(key);
        buf.writeBoolean(down);
        buf.writeBoolean(repeat);
        ClientPlayNetworking.send(RemoteNetworking.KEY, buf);
    }
}
