package com.example.ccperipherals.client;

import com.example.ccperipherals.block.ComputerSliderBlockEntity;
import com.example.ccperipherals.network.SliderNetworking;
import com.example.ccperipherals.util.SliderRange;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * A slider with - and + buttons for single steps. Moves are sent to the server at most once a tick, and the
 * screen follows along if a computer changes the range or value while it is open.
 */
public class SliderScreen extends Screen {
    private final BlockPos pos;
    /** A copy of the block's numbers that the player is editing. */
    private final SliderRange range = new SliderRange();
    private Knob knob;
    private int sentValue;
    // What the block entity last said, to spot changes from the server.
    private int seenMin;
    private int seenMax;
    private int seenValue;

    public SliderScreen(BlockPos pos) {
        super(Text.translatable("block.ccperipherals.computer_slider"));
        this.pos = pos;
    }

    @Override
    protected void init() {
        int y = height / 2 - 10;
        knob = addDrawableChild(new Knob(width / 2 - 100, y, 200, 20));
        addDrawableChild(ButtonWidget.builder(Text.literal("-"), button -> step(-1))
            .dimensions(width / 2 - 124, y, 20, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), button -> step(1))
            .dimensions(width / 2 + 104, y, 20, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
            .dimensions(width / 2 - 50, y + 36, 100, 20).build());

        ComputerSliderBlockEntity slider = slider();
        if (slider != null) load(slider.getRange());
    }

    private ComputerSliderBlockEntity slider() {
        return client != null && client.world != null
            && client.world.getBlockEntity(pos) instanceof ComputerSliderBlockEntity slider ? slider : null;
    }

    private void load(SliderRange server) {
        seenMin = server.min();
        seenMax = server.max();
        seenValue = server.value();
        range.setRange(seenMin, seenMax);
        range.setValue(seenValue);
        sentValue = range.value();
        knob.refresh();
    }

    private void step(int amount) {
        range.setValue(range.value() + amount);
        knob.refresh();
    }

    private void send() {
        if (range.value() == sentValue || client == null || client.getNetworkHandler() == null) return;
        sentValue = range.value();
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        buf.writeVarInt(sentValue);
        ClientPlayNetworking.send(SliderNetworking.SET_VALUE, buf);
    }

    @Override
    public void tick() {
        ComputerSliderBlockEntity slider = slider();
        if (slider == null || client.player == null
            || client.player.squaredDistanceTo(Vec3d.ofCenter(pos)) > SliderNetworking.REACH * SliderNetworking.REACH) {
            close();
            return;
        }

        send();

        SliderRange server = slider.getRange();
        boolean rangeChanged = server.min() != seenMin || server.max() != seenMax;
        // Don't pull the knob out from under the mouse for a value change, only for a range change.
        if (rangeChanged || (!isDragging() && server.value() != seenValue)) load(server);
    }

    @Override
    public void removed() {
        send(); // A last move made just before closing.
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 38, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(range.min() + " to " + range.max()),
            width / 2, height / 2 - 24, 0xA0A0A0);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private class Knob extends SliderWidget {
        Knob(int x, int y, int width, int height) {
            super(x, y, width, height, Text.empty(), 0);
            updateMessage();
        }

        /** Move the knob to match the range. */
        void refresh() {
            value = range.fraction();
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(Integer.toString(range.value())));
        }

        @Override
        protected void applyValue() {
            range.setValue(range.valueAt(value));
        }
    }
}
