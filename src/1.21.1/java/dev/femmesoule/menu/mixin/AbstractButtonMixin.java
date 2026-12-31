package dev.femmesoule.menu.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.femmesoule.menu.TitleScene;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractButton.class)
abstract class AbstractButtonMixin {
	@WrapOperation(
		method = "renderWidget",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V")
	)
	private void femmeSoule$drawThemed(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height, Operation<Void> original) {
		AbstractButton button = (AbstractButton) (Object) this;
		if (!TitleScene.isThemed()) {
			original.call(graphics, sprite, x, y, width, height);
			return;
		}

		// the game has already set the alpha of the button, it would be applied twice
		graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
		TitleScene.drawButton(graphics, button, button.isHoveredOrFocused());
		// buttons with an icon draw it right after this and need blending
		RenderSystem.enableBlend();
	}
}
