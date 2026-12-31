package dev.femmesoule.menu.mixin;

import dev.femmesoule.menu.TitleScene;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class ScreenMixin {
	@Shadow
	public int width;
	@Shadow
	public int height;

	@Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"))
	private void femmeSoule$beginScreen(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		TitleScene.beginScreen(mouseX, mouseY);
	}

	@Inject(method = "extractPanorama", at = @At("HEAD"), cancellable = true)
	private void femmeSoule$drawScene(GuiGraphicsExtractor graphics, float partialTick, CallbackInfo ci) {
		if (!((Object) this instanceof TitleScreen) && TitleScene.drawMenu(graphics, this.width, this.height)) {
			ci.cancel();
		}
	}

	@Inject(method = "extractMenuBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIII)V", at = @At("HEAD"), cancellable = true)
	private void femmeSoule$skipOverlay(GuiGraphicsExtractor graphics, int x, int y, int width, int height, CallbackInfo ci) {
		if (TitleScene.isThemed()) {
			ci.cancel();
		}
	}

	// the blur would also cover the scene here, on newer versions it stays sharp
	@Inject(method = "renderBlurredBackground", at = @At("HEAD"), cancellable = true)
	private void femmeSoule$skipBlur(CallbackInfo ci) {
		if (TitleScene.isThemed()) {
			ci.cancel();
		}
	}
}
