package dev.femmesoule.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

// blit takes a color only since 1.21.2, here it has to be set for everything that is drawn
final class TintedBlit {
	private TintedBlit() {
	}

	static void draw(GuiGraphics gui, ResourceLocation texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight, int color) {
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		gui.setColor(FastColor.ARGB32.red(color) / 255.0F, FastColor.ARGB32.green(color) / 255.0F, FastColor.ARGB32.blue(color) / 255.0F, FastColor.ARGB32.alpha(color) / 255.0F);
		gui.blit(texture, x, y, u, v, width, height, textureWidth, textureHeight);
		gui.setColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.disableBlend();
	}

	static int white(float alpha) {
		return FastColor.ARGB32.color(Math.round(255.0F * alpha), 0xFFFFFF);
	}
}
