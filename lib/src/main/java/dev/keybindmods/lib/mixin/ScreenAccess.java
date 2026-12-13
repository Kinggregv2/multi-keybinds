package dev.keybindmods.lib.mixin;

import dev.keybindmods.lib.mc.McButtons;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Lets the mods add buttons to any screen. */
@Mixin(Screen.class)
public abstract class ScreenAccess implements McButtons.WidgetAdder {
	//? if >=1.19.3 {
	@Shadow
	protected abstract <T extends net.minecraft.client.gui.components.events.GuiEventListener & net.minecraft.client.gui.components.Renderable & net.minecraft.client.gui.narration.NarratableEntry> T addRenderableWidget(T widget);
	//?} else if >=1.17 {
	/*@Shadow
	protected abstract <T extends net.minecraft.client.gui.components.events.GuiEventListener & net.minecraft.client.gui.components.Widget & net.minecraft.client.gui.narration.NarratableEntry> T addRenderableWidget(T widget);
	*///?} else {
	/*@Shadow
	protected abstract <T extends net.minecraft.client.gui.components.AbstractWidget> T addButton(T widget);
	*///?}

	@Override
	public void keybindmodslib$addButton(final Button button) {
		//? if >=1.17 {
		this.addRenderableWidget(button);
		//?} else
		/*this.addButton(button);*/
	}
}
