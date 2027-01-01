package com.example.ccperipherals.compat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** A screen with a dimmed background and, if wanted, a panel behind its widgets. */
public abstract class CompatScreen extends Screen {
    protected CompatScreen(Text title) {
        super(title);
    }

    /** Draw behind the widgets. */
    protected void drawPanel(DrawContext context) {
    }

    /** This version doesn't draw the background by itself. */
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        drawPanel(context);
        super.render(context, mouseX, mouseY, delta);
    }
}
