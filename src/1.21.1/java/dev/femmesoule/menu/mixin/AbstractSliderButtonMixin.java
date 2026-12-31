package dev.femmesoule.menu.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.femmesoule.menu.TitleScene;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSliderButton.class)
abstract class AbstractSliderButtonMixin {
	private static final String BLIT = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V";

	@WrapOperation(method = "renderWidget", at = @At(value = "INVOKE", ordinal = 0, target = BLIT))
	private void femmeSoule$track(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height, Operation<Void> original) {
		AbstractWidget slider = (AbstractWidget) (Object) this;
		if (!TitleScene.isThemed()) {
			original.call(graphics, sprite, x, y, width, height);
			return;
		}

		// the game has already set the alpha of the slider, it would be applied twice
		graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
		TitleScene.drawButton(graphics, slider, slider.isHoveredOrFocused());
	}

	@WrapOperation(method = "renderWidget", at = @At(value = "INVOKE", ordinal = 1, target = BLIT))
	private void femmeSoule$handle(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!TitleScene.drawSliderHandle(graphics, (AbstractWidget) (Object) this, x, y, width, height)) {
			original.call(graphics, sprite, x, y, width, height);
		}
	}
}
