package com.example.ccperipherals.remote;

import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A remote control for a CC: Tweaked computer, turtle or command computer.
 *
 * <p>Sneak and right-click a computer to link the remote to it. Right-click in the air to open the remote, then
 * press Enter, Space, the arrow keys, Backspace or Control (on the keyboard or on screen). Sneak and right-click, or
 * right-click with the remote in the off hand, to send keys without the screen until the next right-click. The computer gets
 * ordinary {@code key} and {@code key_up} events, so programs can't tell the difference from a real keyboard.
 */
public class RemoteItem extends Item {
    private static final String NBT_COMPUTER = "Computer";

    /** What the client does when the remote is used. Set by the client at startup. */
    public interface ClientHandler {
        void onUse(PlayerEntity user, Hand hand, int computerId);
    }

    public static ClientHandler clientHandler = (user, hand, computerId) -> {
    };

    public RemoteItem() {
        super(new FabricItemSettings().maxCount(1));
    }

    /** @return the id of the computer this remote is linked to, or -1. */
    public static int getComputerId(ItemStack stack) {
        if (!(stack.getItem() instanceof RemoteItem) || stack.getNbt() == null || !stack.getNbt().contains(NBT_COMPUTER)) {
            return -1;
        }
        return stack.getNbt().getInt(NBT_COMPUTER);
    }

    /** @return the linked computer of the remote the player holds (either hand), or -1 if they hold none. */
    public static int heldComputerId(PlayerEntity player) {
        int id = getComputerId(player.getMainHandStack());
        return id >= 0 ? id : getComputerId(player.getOffHandStack());
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        // Without sneaking the computer opens its own screen instead.
        if (player == null || !player.isSneaking()) return ActionResult.PASS;

        World world = context.getWorld();
        if (!(world.getBlockEntity(context.getBlockPos()) instanceof AbstractComputerBlockEntity computer)) {
            return ActionResult.PASS;
        }
        if (world.isClient) return ActionResult.SUCCESS;

        computer.createServerComputer(); // Gives a computer that has never run its id.
        int id = computer.getComputerID();
        context.getStack().getOrCreateNbt().putInt(NBT_COMPUTER, id);
        player.sendMessage(Text.translatable("item.ccperipherals.remote.linked", id), true);
        world.playSound(null, context.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), SoundCategory.PLAYERS, 0.6f, 1.6f);
        return ActionResult.CONSUME;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        int id = getComputerId(stack);
        if (world.isClient) {
            if (id >= 0 && !user.isSpectator()) clientHandler.onUse(user, hand, id);
        } else if (id < 0) {
            user.sendMessage(Text.translatable("item.ccperipherals.remote.unlinked"), true);
        }
        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        int id = getComputerId(stack);
        if (id >= 0) {
            tooltip.add(Text.translatable("item.ccperipherals.remote.linked", id).formatted(Formatting.GRAY));
        } else {
            tooltip.add(Text.translatable("item.ccperipherals.remote.unlinked").formatted(Formatting.GRAY));
            tooltip.add(Text.translatable("item.ccperipherals.remote.hint").formatted(Formatting.DARK_GRAY));
        }
    }
}
