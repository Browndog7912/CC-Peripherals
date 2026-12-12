package com.example.ccperipherals.tablet;

import dan200.computercraft.shared.computer.core.ComputerFamily;
import dan200.computercraft.shared.pocket.core.PocketServerComputer;
import dan200.computercraft.shared.pocket.items.PocketComputerItem;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

/**
 * An advanced pocket computer with a bigger screen.
 *
 * <p>Extending CC: Tweaked's pocket computer item means everything else works as it does there: files, labels,
 * upgrades, dyeing, the {@code pocket} API and the screen shown in your hand. These are CC: Tweaked internals
 * rather than its public API, so check this class when updating CC: Tweaked.
 */
public class TabletItem extends PocketComputerItem {
    /** Screen size in characters. A pocket computer is 26x20 and a desktop computer is 51x19. */
    public static final int SCREEN_WIDTH = 51;
    public static final int SCREEN_HEIGHT = 20;

    public TabletItem() {
        super(new FabricItemSettings().maxCount(1), ComputerFamily.ADVANCED);
    }

    @Override
    public PocketServerComputer createServerComputer(ServerWorld world, Entity entity, @Nullable Inventory inventory,
                                                     ItemStack stack) {
        PocketServerComputer computer = super.createServerComputer(world, entity, inventory, stack);
        // CC: Tweaked creates the terminal at pocket size. A new computer doesn't start running until its next
        // tick, so programs only ever see the tablet size. Does nothing if the terminal is already this size.
        computer.getAPIEnvironment().getTerminal().resize(SCREEN_WIDTH, SCREEN_HEIGHT);
        return computer;
    }
}
