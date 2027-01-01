package com.example.ccperipherals.fabric;

import com.example.ccperipherals.CCPeripherals;
import com.example.ccperipherals.compat.CcCompat;
import com.example.ccperipherals.peripheral.PlayerSensorPeripheral;
import com.example.ccperipherals.platform.PeripheralBlockEntity;
import com.example.ccperipherals.platform.Platform;
import dan200.computercraft.api.peripheral.PeripheralLookup;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.math.BlockPos;

import java.util.function.BiFunction;

public class CCPeripheralsFabric implements ModInitializer, Platform {
    @Override
    public void onInitialize() {
        CCPeripherals.init(this);
        CCPeripherals.registerBlocks();
        CCPeripherals.registerItems();
        CCPeripherals.registerSounds();
        CCPeripherals.registerBlockEntities();
        CCPeripherals.registerCreativeTab();
        CcCompat.registerPocketUpgrades();

        CCPeripherals.peripheralBlockEntityTypes().forEach(CCPeripheralsFabric::expose);
        FabricServerNetworking.register();

        // Player Sensor join/leave events go to every sensor that has a computer attached.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
            PlayerSensorPeripheral.broadcast("player_join", handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            PlayerSensorPeripheral.broadcast("player_leave", handler.getPlayer()));
    }

    private static <T extends BlockEntity> void expose(BlockEntityType<T> type) {
        PeripheralLookup.get().registerForBlockEntity((be, side) -> ((PeripheralBlockEntity) be).getPeripheral(), type);
    }

    @Override
    public ItemGroup.Builder creativeTabBuilder() {
        return FabricItemGroup.builder();
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block block) {
        return FabricBlockEntityTypeBuilder.<T>create(factory::apply, block).build();
    }
}
