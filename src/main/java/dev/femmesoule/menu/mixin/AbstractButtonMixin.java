package dev.femmesoule.menu.mixin;

import dev.femmesoule.menu.TitleScene;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractButton.class)
abstract class AbstractButtonMixin {
	@Shadow
	private Supplier<Boolean> overrideRenderHighlightedSprite;

	@Inject(method = "extractDefaultSprite", at = @At("HEAD"), cancellable = true)
	private void femmeSoule$drawThemed(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		AbstractButton button = (AbstractButton) (Object) this;
		boolean highlighted = this.overrideRenderHighlightedSprite != null ? this.overrideRenderHighlightedSprite.get() : button.isHoveredOrFocused();
		if (TitleScene.drawButton(graphics, button, highlighted)) {
			ci.cancel();
		}
	}
}
