package dev.femmesoule.menu.mixin.modmenu;

import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.terraformersmc.modmenu.util.mod.fabric.FabricMod", remap = false)
abstract class FabricModMixin {
	@Shadow
	public abstract String getId();

	@Inject(method = "getCredits", at = @At("HEAD"), cancellable = true, require = 0)
	private void femmeSoule$hideCreditsBlock(CallbackInfoReturnable<SortedMap<String, Set<String>>> cir) {
		if ("femme_soule_menu".equals(this.getId())) {
			cir.setReturnValue(new TreeMap<>());
		}
	}
}
