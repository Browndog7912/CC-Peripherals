package com.example.ccperipherals.platform;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.math.BlockPos;

import java.util.function.BiFunction;

/** The few things the shared code needs that each loader does differently. */
public interface Platform {
    ItemGroup.Builder creativeTabBuilder();

    <T extends BlockEntity> BlockEntityType<T> blockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block block);
}
