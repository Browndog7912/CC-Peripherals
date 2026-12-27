package com.example.ccperipherals.client;

import com.example.ccperipherals.block.JoystickBlockEntity;
import com.example.ccperipherals.network.JoystickNetworking;
import com.example.ccperipherals.util.JoystickMath;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

/**
 * Drag the red knob to move the stick; let go and it springs back to centre. The arrow keys or WASD push it too,
 * and the Fire button (or Space) is the joystick's button. Up on the screen is forward on the joystick.
 */
public class JoystickScreen extends Screen {
    private static final int RADIUS = 60;
    /** Send again at least this often while the stick is off centre, so the block knows it is still held. */
    private static final int HEARTBEAT_TICKS = 10;

    private final BlockPos pos;
    private final Set<Integer> keys = new HashSet<>();
    private int x;
    private int y;
    private boolean dragging;
    private boolean mouseFire;
    private int sentX;
    private int sentY;
    private boolean sentFire;
    private int sinceSent;
    private int centreX;
    private int centreY;

    public JoystickScreen(BlockPos pos) {
        super(Text.translatable("block.ccperipherals.joystick"));
        this.pos = pos;
    }

    @Override
    protected void init() {
        centreX = width / 2;
        centreY = height / 2 - 12;
        addDrawableChild(new FireButton(centreX - 40, centreY + RADIUS + 14, 80, 20));
    }

    private boolean fire() {
        return mouseFire || keys.contains(GLFW.GLFW_KEY_SPACE);
    }

    private void setFromMouse(double mouseX, double mouseY) {
        int[] point = JoystickMath.limit(
            (int) Math.round((mouseX - centreX) / RADIUS * JoystickMath.MAX),
            (int) Math.round((centreY - mouseY) / RADIUS * JoystickMath.MAX));
        x = point[0];
        y = point[1];
    }

    private void setFromKeys() {
        int dx = (down(GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D) ? 1 : 0) - (down(GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A) ? 1 : 0);
        int dy = (down(GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_W) ? 1 : 0) - (down(GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_S) ? 1 : 0);
        int[] point = JoystickMath.limit(dx * JoystickMath.MAX, dy * JoystickMath.MAX); // Diagonals are pulled in to length 1.
        x = point[0];
        y = point[1];
    }

    private boolean down(int a, int b) {
        return keys.contains(a) || keys.contains(b);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double dx = mouseX - centreX;
        double dy = mouseY - centreY;
        if (button == 0 && dx * dx + dy * dy <= (RADIUS + 8) * (RADIUS + 8)) {
            dragging = true;
            setFromMouse(mouseX, mouseY);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging) {
            setFromMouse(mouseX, mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        // Let go wherever the mouse is: the stick springs back and the button comes up.
        if (dragging) {
            dragging = false;
            setFromKeys();
        }
        mouseFire = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (isControlKey(keyCode)) {
            keys.add(keyCode);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers); // Escape closes the screen.
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (isControlKey(keyCode)) {
            keys.remove(keyCode);
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    private static boolean isControlKey(int key) {
        return switch (key) {
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT,
                 GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_S, GLFW.GLFW_KEY_D, GLFW.GLFW_KEY_SPACE -> true;
            default -> false;
        };
    }

    @Override
    public void tick() {
        if (client == null || client.player == null || client.world == null
            || !(client.world.getBlockEntity(pos) instanceof JoystickBlockEntity)
            || client.player.squaredDistanceTo(Vec3d.ofCenter(pos)) > JoystickNetworking.REACH * JoystickNetworking.REACH) {
            close();
            return;
        }
        if (!dragging) setFromKeys();

        boolean fire = fire();
        boolean changed = x != sentX || y != sentY || fire != sentFire;
        boolean held = x != 0 || y != 0 || fire;
        if (changed || (held && ++sinceSent >= HEARTBEAT_TICKS)) send(x, y, fire);
    }

    private void send(int sendX, int sendY, boolean fire) {
        if (client == null || client.getNetworkHandler() == null) return;
        sentX = sendX;
        sentY = sendY;
        sentFire = fire;
        sinceSent = 0;
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        buf.writeInt(sendX);
        buf.writeInt(sendY);
        buf.writeBoolean(fire);
        ClientPlayNetworking.send(JoystickNetworking.SET, buf);
    }

    @Override
    public void removed() {
        // Let go of everything.
        if (sentX != 0 || sentY != 0 || sentFire) send(0, 0, false);
    }

    private static void disc(DrawContext context, int cx, int cy, int radius, int colour) {
        for (int dy = -radius; dy <= radius; dy++) {
            int half = (int) Math.sqrt((double) radius * radius - (double) dy * dy);
            context.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, colour);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        disc(context, centreX, centreY, RADIUS + 3, 0xFF6B6F7A);
        disc(context, centreX, centreY, RADIUS, 0xFF1E1F24);
        context.fill(centreX - RADIUS, centreY, centreX + RADIUS + 1, centreY + 1, 0xFF33353C);
        context.fill(centreX, centreY - RADIUS, centreX + 1, centreY + RADIUS + 1, 0xFF33353C);

        int knobX = centreX + x * RADIUS / JoystickMath.MAX;
        int knobY = centreY - y * RADIUS / JoystickMath.MAX;
        disc(context, knobX, knobY, 11, 0xFF5A1512);
        disc(context, knobX, knobY, 9, 0xFFD2322D);
        disc(context, knobX - 3, knobY - 3, 3, 0xFFF08A84);

        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, centreY - RADIUS - 22, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
            Text.literal(String.format("x %.2f   y %.2f", x / 100.0, y / 100.0)), width / 2, centreY - RADIUS - 11, 0xA0A0A0);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("gui.ccperipherals.joystick.hint"),
            width / 2, centreY + RADIUS + 40, 0x707580);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    /** Held down while the mouse button is. */
    private class FireButton extends ClickableWidget {
        FireButton(int x, int y, int width, int height) {
            super(x, y, width, height, Text.translatable("gui.ccperipherals.joystick.fire"));
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            mouseFire = true;
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            boolean pressed = fire();
            context.fill(getX(), getY(), getX() + width, getY() + height, pressed ? 0xFFE0A030 : isHovered() ? 0xFF50535C : 0xFF3A3C44);
            context.drawBorder(getX(), getY(), width, height, pressed ? 0xFFFFD27A : 0xFF7A7F8C);
            context.drawCenteredTextWithShadow(textRenderer, getMessage(), getX() + width / 2, getY() + (height - 8) / 2, 0xFFFFFF);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            builder.put(NarrationPart.TITLE, getMessage());
        }
    }
}
