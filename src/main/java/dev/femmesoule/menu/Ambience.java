package dev.femmesoule.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fStack;

final class Ambience {
	private static final int GLOW_SIZE = 256;
	private static final int SPARKS = 26;
	private static final int BOKEH = 7;
	private static final int BOKEH_SEED = 100;
	private static final int[] COLORS = {0xE0708F, 0xF09A78, 0xFBE9EE};

	private Ambience() {
	}

	static void glow(GuiGraphicsExtractor graphics, float x, float y, float width, float height, int color, float alpha) {
		int opacity = Math.min(255, Math.round(255.0F * alpha));
		if (opacity > 0) {
			Matrix3x2fStack pose = graphics.pose();
			pose.pushMatrix();
			pose.translate(x - width / 2.0F, y - height / 2.0F);
			pose.scale(width / GLOW_SIZE, height / GLOW_SIZE);
			graphics.blit(RenderPipelines.GUI_TEXTURED, SceneAssets.GLOW, 0, 0, 0.0F, 0.0F, GLOW_SIZE, GLOW_SIZE, GLOW_SIZE, GLOW_SIZE, ARGB.color(opacity, color));
			pose.popMatrix();
		}
	}

	static void sparks(GuiGraphicsExtractor graphics, int width, int height, float seconds, float look, float alpha) {
		for (int i = 0; i < SPARKS; i++) {
			float nearness = 0.5F + 0.5F * noise(i, 1);
			float flicker = 0.75F + 0.25F * Mth.sin(seconds * (1.2F + noise(i, 2)) + i);
			particle(graphics, i, COLORS[i % 3], width, height, seconds, look * nearness, height * 0.022F * nearness, 12.0F + 10.0F * noise(i, 3), alpha * 0.8F * nearness * flicker);
		}
	}

	static void bokeh(GuiGraphicsExtractor graphics, int width, int height, float seconds, float look, float alpha) {
		for (int i = BOKEH_SEED; i < BOKEH_SEED + BOKEH; i++) {
			particle(graphics, i, COLORS[i % 2], width, height, seconds, look * 2.5F, height * (0.1F + 0.1F * noise(i, 1)), 20.0F + 14.0F * noise(i, 3), alpha * 0.16F);
		}
	}

	private static void particle(GuiGraphicsExtractor graphics, int seed, int color, int width, int height, float seconds, float shift, float size, float lifetime, float alpha) {
		float cycles = seconds / lifetime + noise(seed, 4);
		int cycle = Mth.floor(cycles);
		float age = cycles - cycle;
		float x = width * noise(seed, 5 + cycle) + height * 0.03F * Mth.sin(seconds * 0.5F + seed) - height * 0.012F * shift;
		float y = height * (1.05F - age * (0.6F + 0.4F * noise(seed, 6 + cycle)));
		glow(graphics, x, y, size, size, color, alpha * Mth.sin((float) Math.PI * age));
	}

	private static float noise(int seed, int salt) {
		int hash = seed * 0x27D4EB2D + salt * 0x165667B1;
		hash = (hash ^ hash >>> 15) * 0x85EBCA6B;
		hash = (hash ^ hash >>> 13) * 0xC2B2AE35;
		return ((hash ^ hash >>> 16) & 0xFFFF) / 65535.0F;
	}
}
