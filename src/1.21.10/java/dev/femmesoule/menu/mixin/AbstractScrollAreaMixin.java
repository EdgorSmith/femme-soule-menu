package dev.femmesoule.menu.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.femmesoule.menu.TitleScene;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractScrollArea.class)
abstract class AbstractScrollAreaMixin {
	private static final String BLIT = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/ResourceLocation;IIII)V";

	@WrapOperation(method = "renderScrollbar", at = @At(value = "INVOKE", ordinal = 0, target = BLIT))
	private void femmeSoule$track(GuiGraphics graphics, RenderPipeline pipeline, ResourceLocation sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!TitleScene.drawScrollTrack(graphics, x, y, width, height)) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
		}
	}

	@WrapOperation(method = "renderScrollbar", at = @At(value = "INVOKE", ordinal = 1, target = BLIT))
	private void femmeSoule$scroller(GuiGraphics graphics, RenderPipeline pipeline, ResourceLocation sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!TitleScene.drawScroller(graphics, (AbstractWidget) (Object) this, x, y, width, height)) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
		}
	}
}
