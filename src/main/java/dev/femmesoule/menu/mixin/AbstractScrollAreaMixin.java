package dev.femmesoule.menu.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.femmesoule.menu.TitleScene;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractScrollArea.class)
abstract class AbstractScrollAreaMixin {
	private static final String BLIT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V";

	@WrapOperation(
		method = "extractScrollbar",
		at = {
			@At(value = "INVOKE", ordinal = 0, target = BLIT),
			@At(value = "INVOKE", ordinal = 2, target = BLIT)
		}
	)
	private void femmeSoule$track(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!TitleScene.drawScrollTrack(graphics, x, y, width, height)) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
		}
	}

	@WrapOperation(
		method = "extractScrollbar",
		at = {
			@At(value = "INVOKE", ordinal = 1, target = BLIT),
			@At(value = "INVOKE", ordinal = 3, target = BLIT)
		}
	)
	private void femmeSoule$scroller(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!TitleScene.drawScroller(graphics, (AbstractWidget) (Object) this, x, y, width, height)) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
		}
	}
}
