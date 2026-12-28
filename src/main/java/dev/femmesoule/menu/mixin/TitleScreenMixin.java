package dev.femmesoule.menu.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import dev.femmesoule.menu.TitleScene;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
abstract class TitleScreenMixin extends Screen {
	private TitleScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("HEAD"))
	private void femmeSoule$forgetWidgets(CallbackInfo ci) {
		TitleScene.onWidgetsRebuilt();
	}

	@WrapMethod(method = "extractRenderState")
	private void femmeSoule$endScene(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, Operation<Void> original) {
		try {
			original.call(graphics, mouseX, mouseY, partialTick);
		} finally {
			TitleScene.endTitle();
		}
	}

	@WrapOperation(
		method = "extractRenderState",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/TitleScreen;extractPanorama(Lnet/minecraft/client/gui/GuiGraphicsExtractor;F)V")
	)
	private void femmeSoule$drawScene(TitleScreen screen, GuiGraphicsExtractor graphics, float partialTick, Operation<Void> original) {
		if (!TitleScene.drawTitle(graphics, this.width, this.height, this.children())) {
			original.call(screen, graphics, partialTick);
		}
	}

	@WrapOperation(
		method = "extractRenderState",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/components/LogoRenderer;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IF)V"
		)
	)
	private void femmeSoule$moveLogo(LogoRenderer logo, GuiGraphicsExtractor graphics, int width, float alpha, Operation<Void> original) {
		TitleScene.drawInColumn(graphics, width, this.height, true, () -> original.call(logo, graphics, width, alpha));
	}

	@WrapOperation(
		method = "extractRenderState",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/components/SplashRenderer;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;ILnet/minecraft/client/gui/Font;F)V"
		)
	)
	private void femmeSoule$moveSplash(SplashRenderer splash, GuiGraphicsExtractor graphics, int width, Font font, float alpha, Operation<Void> original) {
		TitleScene.drawSplash(graphics, width, this.height, () -> original.call(splash, graphics, width, font, alpha));
	}

	@WrapOperation(
		method = "extractRenderState",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/realmsclient/gui/screens/RealmsNotificationsScreen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
		)
	)
	private void femmeSoule$moveRealmsIcons(RealmsNotificationsScreen notifications, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, Operation<Void> original) {
		TitleScene.drawInColumn(graphics, this.width, this.height, false, () -> original.call(notifications, graphics, mouseX, mouseY, partialTick));
	}
}
