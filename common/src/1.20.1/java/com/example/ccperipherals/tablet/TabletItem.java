package com.example.ccperipherals.tablet;

import dan200.computercraft.core.terminal.Terminal;
import dan200.computercraft.shared.computer.core.ComputerFamily;
import dan200.computercraft.shared.computer.core.ServerComputer;
import dan200.computercraft.shared.pocket.core.PocketBrain;
import dan200.computercraft.shared.pocket.core.PocketHolder;
import dan200.computercraft.shared.pocket.items.PocketComputerItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Field;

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

    /** CC: Tweaked has no way to reach a computer's terminal here, so read its private field. */
    private static final Field TERMINAL = terminalField();

    public TabletItem() {
        super(new Item.Settings().maxCount(1), ComputerFamily.ADVANCED);
    }

    @Override
    public PocketBrain getOrCreateBrain(PocketHolder holder, ItemStack stack) {
        PocketBrain brain = super.getOrCreateBrain(holder, stack);
        // CC: Tweaked creates the terminal at pocket size. A new computer doesn't start running until its next
        // tick, so programs only ever see the tablet size. Does nothing if the terminal is already this size.
        try {
            ((Terminal) TERMINAL.get(brain.computer())).resize(SCREEN_WIDTH, SCREEN_HEIGHT);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Could not resize the tablet's screen", e);
        }
        return brain;
    }

    private static Field terminalField() {
        try {
            Field field = ServerComputer.class.getDeclaredField("terminal");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("This version of CC: Tweaked is not supported by the tablet", e);
        }
    }
}
