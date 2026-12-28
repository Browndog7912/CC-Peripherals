package com.example.ccperipherals.tape;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A cassette tape. Put it in a Cassette Tape Drive and a computer can record on it and play it back. Sneak and
 * right-click it to switch its write protection on or off (a protected tape can't be recorded over or relabelled).
 * Name it on an anvil to give it a label.
 */
public class CassetteTapeItem extends Item {
    public CassetteTapeItem() {
        super(new FabricItemSettings().maxCount(1));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!user.isSneaking()) return TypedActionResult.pass(stack);

        if (!world.isClient) {
            boolean now = !TapeNbt.isProtected(stack);
            TapeNbt.setProtected(stack, now);
            user.sendMessage(Text.translatable(now
                ? "item.ccperipherals.cassette_tape.protected_on"
                : "item.ccperipherals.cassette_tape.protected_off"), true);
            world.playSound(null, user.getBlockPos(), SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.PLAYERS, 0.5f, now ? 0.8f : 1.2f);
        }
        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        int length = TapeNbt.length(stack);
        tooltip.add((length == 0
            ? Text.translatable("item.ccperipherals.cassette_tape.blank")
            : Text.translatable("item.ccperipherals.cassette_tape.used", length, TapeData.CAPACITY)).formatted(Formatting.GRAY));
        if (TapeNbt.isProtected(stack)) {
            tooltip.add(Text.translatable("item.ccperipherals.cassette_tape.protected").formatted(Formatting.RED));
        }
    }
}
