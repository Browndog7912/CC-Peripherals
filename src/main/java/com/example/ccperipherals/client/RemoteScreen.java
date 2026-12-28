package com.example.ccperipherals.client;

import com.example.ccperipherals.network.RemoteNetworking;
import com.example.ccperipherals.remote.RemoteItem;
import com.example.ccperipherals.remote.RemoteKeys;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;

import java.util.HashSet;
import java.util.Set;

/**
 * The remote's screen. Click and hold the buttons, or use the matching keys on your keyboard. Control on the
 * screen (and Shift) stays down until you click it again, so you can hold it while pressing other buttons.
 */
public class RemoteScreen extends Screen {
    private static final int PANEL_WIDTH = 180;
    private static final int PANEL_HEIGHT = 216;

    private final int computerId;
    /** Keys currently down on the computer. */
    private final Set<Integer> held = new HashSet<>();
    /** The key held by the mouse button right now, so it is let go when the button is released anywhere. */
    private Integer mouseKey;
    private int left;
    private int top;

    public RemoteScreen(int computerId) {
        super(Text.translatable("item.ccperipherals.remote"));
        this.computerId = computerId;
    }

    @Override
    protected void init() {
        left = (width - PANEL_WIDTH) / 2;
        top = (height - PANEL_HEIGHT) / 2;
        int x = left + 14;
        int y = top + 42;
        addDrawableChild(new KeyButton(x + 30, y, 28, 24, "^", RemoteKeys.UP, false));
        addDrawableChild(new KeyButton(x, y + 26, 28, 24, "<", RemoteKeys.LEFT, false));
        addDrawableChild(new KeyButton(x + 60, y + 26, 28, 24, ">", RemoteKeys.RIGHT, false));
        addDrawableChild(new KeyButton(x + 30, y + 52, 28, 24, "v", RemoteKeys.DOWN, false));

        int rx = left + 110;
        addDrawableChild(new KeyButton(rx, y, 56, 24, "Enter", RemoteKeys.ENTER, false));
        addDrawableChild(new KeyButton(rx, y + 26, 56, 24, "Backspace", RemoteKeys.BACKSPACE, false));
        addDrawableChild(new KeyButton(rx, y + 52, 56, 24, "Ctrl", RemoteKeys.LEFT_CONTROL, true));
        addDrawableChild(new KeyButton(x, y + 82, 74, 20, "Tab", RemoteKeys.TAB, false));
        addDrawableChild(new KeyButton(x + 78, y + 82, 74, 20, "Shift", RemoteKeys.LEFT_SHIFT, true));
        addDrawableChild(new KeyButton(x, y + 106, 152, 20, "Space", RemoteKeys.SPACE, false));
        for (int i = 1; i <= 10; i++) { // 1 to 9, then 0, like the keyboard
            int digit = i % 10;
            addDrawableChild(new KeyButton(x + (i - 1) * 15, y + 130, 14, 20, Integer.toString(digit), RemoteKeys.ZERO + digit, false));
        }
    }

    private void press(int key, boolean repeat) {
        boolean wasDown = !held.add(key);
        send(key, true, repeat || wasDown);
    }

    private void release(int key) {
        if (held.remove(key)) send(key, false, false);
    }

    private void send(int key, boolean down, boolean repeat) {
        if (client == null || client.getNetworkHandler() == null) return;
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(key);
        buf.writeBoolean(down);
        buf.writeBoolean(repeat);
        ClientPlayNetworking.send(RemoteNetworking.KEY, buf);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (RemoteKeys.isAllowed(keyCode)) {
            press(keyCode, false); // Holding a key makes the game send this again, which counts as a repeat.
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers); // Escape closes the screen.
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (RemoteKeys.isAllowed(keyCode)) {
            release(keyCode);
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (mouseKey != null) {
            release(mouseKey);
            mouseKey = null;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void tick() {
        // Close if the remote was dropped, swapped or re-linked to another computer.
        if (client == null || client.player == null || RemoteItem.heldComputerId(client.player) != computerId) close();
    }

    @Override
    public void removed() {
        // Never leave a key stuck down on the computer.
        for (int key : new HashSet<>(held)) release(key);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        context.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF1E1F24);
        context.drawBorder(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF6B6F7A);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top + 10, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("gui.ccperipherals.remote.computer", computerId),
            width / 2, top + 24, 0xA0A0A0);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("gui.ccperipherals.remote.hint"),
            width / 2, top + PANEL_HEIGHT - 16, 0x707580);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private class KeyButton extends ClickableWidget {
        private final int key;
        private final boolean latch;

        KeyButton(int x, int y, int width, int height, String label, int key, boolean latch) {
            super(x, y, width, height, Text.literal(label));
            this.key = key;
            this.latch = latch;
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            if (latch) {
                if (held.contains(key)) release(key);
                else press(key, false);
            } else {
                press(key, false);
                mouseKey = key;
            }
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            boolean down = held.contains(key);
            int colour = down ? 0xFF3D7BE0 : isHovered() ? 0xFF50535C : 0xFF3A3C44;
            context.fill(getX(), getY(), getX() + width, getY() + height, colour);
            context.drawBorder(getX(), getY(), width, height, down ? 0xFF9CC0FF : 0xFF7A7F8C);
            context.drawCenteredTextWithShadow(textRenderer, getMessage(),
                getX() + width / 2, getY() + (height - 8) / 2, 0xFFFFFF);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            builder.put(NarrationPart.TITLE, getMessage());
        }
    }
}
