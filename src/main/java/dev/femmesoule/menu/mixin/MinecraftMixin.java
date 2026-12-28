package dev.femmesoule.menu.mixin;

import dev.femmesoule.menu.TitleScene;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
	@Inject(method = "tick", at = @At("HEAD"))
	private void femmeSoule$releaseScene(CallbackInfo ci) {
		TitleScene.tick();
	}
}
