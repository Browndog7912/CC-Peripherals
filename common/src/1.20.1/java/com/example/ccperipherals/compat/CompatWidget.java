package com.example.ccperipherals.compat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

/** A widget that draws itself; Minecraft names the drawing method differently between versions. */
public abstract class CompatWidget extends ClickableWidget {
    protected CompatWidget(int x, int y, int width, int height, Text message) {
        super(x, y, width, height, message);
    }

    protected abstract void draw(DrawContext context, int mouseX, int mouseY, float delta);

    @Override
    protected void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
        draw(context, mouseX, mouseY, delta);
    }
}
