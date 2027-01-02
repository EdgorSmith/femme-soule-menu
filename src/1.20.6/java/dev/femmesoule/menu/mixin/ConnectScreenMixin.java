package dev.femmesoule.menu.mixin;

import dev.femmesoule.menu.TitleScene;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConnectScreen.class)
abstract class ConnectScreenMixin extends Screen {
	private ConnectScreenMixin(Component title) {
		super(title);
	}

	// the background is drawn inside of render here, so the slide has to come after it
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void femmeSoule$slideAlongButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		for (GuiEventListener listener : this.children()) {
			if (listener instanceof AbstractWidget button) {
				int textBottom = this.height / 2 - 50 + 9;
				TitleScene.drawSlider(graphics, button, button.getY() - textBottom - 3);
				return;
			}
		}
	}
}
