package dev.femmesoule.menu.mixin;

import dev.femmesoule.menu.TitleScene;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSelectionList.class)
abstract class AbstractSelectionListMixin {
	@Inject(method = "extractListBackground", at = @At("HEAD"), cancellable = true)
	private void femmeSoule$background(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (TitleScene.drawListBackground(graphics, (AbstractWidget) (Object) this)) {
			ci.cancel();
		}
	}

	@Inject(method = "extractListSeparators", at = @At("HEAD"), cancellable = true)
	private void femmeSoule$separators(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (TitleScene.drawListLines(graphics, (AbstractWidget) (Object) this)) {
			ci.cancel();
		}
	}
}
