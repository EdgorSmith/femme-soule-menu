package dev.femmesoule.menu;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;

final class Buttons {
	private static final float FADE_IN_MS = 80.0F;
	private static final float FADE_OUT_MS = 170.0F;
	private static final float DISABLED_ALPHA = 0.55F;
	private static final int TOP = 0x1B1219;
	private static final int TOP_LIT = 0x7A3A50;
	private static final int BOTTOM_LIT = 0x3A1826;
	private static final int BONE = 0xFBE9EE;
	private static final int EDGE = 0x5A4A55;
	private static final int EDGE_LIT = 0xE79AAE;
	private static final Map<AbstractWidget, Glow> GLOWS = new WeakHashMap<>();

	private Buttons() {
	}

	static float alpha(AbstractWidget widget) {
		return widget.getAlpha() * (widget.active ? 1.0F : DISABLED_ALPHA);
	}

	static void draw(GuiGraphicsExtractor graphics, AbstractWidget widget, boolean lit, boolean withGlow) {
		float glow = GLOWS.computeIfAbsent(widget, key -> new Glow()).step(lit);
		float alpha = alpha(widget);
		int left = widget.getX();
		int top = widget.getY();
		int right = widget.getRight();
		int bottom = widget.getBottom();
		if (withGlow) {
			Ambience.glow(
				graphics,
				(left + right) / 2.0F,
				(top + bottom) / 2.0F,
				widget.getWidth() * 1.25F + 16.0F,
				widget.getHeight() * 2.6F,
				TitleScene.accent(),
				0.45F * glow * alpha
			);
		}

		float fillAlpha = Math.min(1.0F, 0.8F + 0.14F * glow) * alpha;
		graphics.fillGradient(left + 1, top + 1, right - 1, bottom - 1, mix(TOP, TOP_LIT, glow, fillAlpha), mix(TitleScene.INK, BOTTOM_LIT, glow, fillAlpha));
		graphics.fill(left + 1, top + 1, right - 1, top + 2, color(BONE, (0.06F + 0.14F * glow) * alpha));
		int edge = mix(EDGE, EDGE_LIT, glow, alpha);
		graphics.fill(left + 1, top, right - 1, top + 1, edge);
		graphics.fill(left + 1, bottom - 1, right - 1, bottom, edge);
		graphics.fill(left, top + 1, left + 1, bottom - 1, edge);
		graphics.fill(right - 1, top + 1, right, bottom - 1, edge);
		int half = Math.round((right - left - 8) / 2.0F * glow);
		if (half > 0) {
			int center = (left + right) / 2;
			graphics.fill(center - half, bottom - 2, center + half, bottom - 1, color(BONE, 0.75F * glow * alpha));
		}
	}

	static void handle(GuiGraphicsExtractor graphics, int x, int y, int width, int height, boolean lit, float alpha) {
		int edge = color(lit ? BONE : EDGE_LIT, alpha);
		graphics.fill(x + 1, y, x + width - 1, y + height, edge);
		graphics.fill(x, y + 1, x + width, y + height - 1, edge);
		graphics.fillGradient(x + 1, y + 1, x + width - 1, y + height - 1, color(lit ? 0xE07E98 : 0xC05A74, alpha), color(lit ? 0xA85068 : TOP_LIT, alpha));
	}

	static void field(GuiGraphicsExtractor graphics, AbstractWidget widget) {
		int left = widget.getX();
		int top = widget.getY();
		int right = widget.getRight();
		int bottom = widget.getBottom();
		float alpha = alpha(widget);
		float lit = !widget.active ? 0.0F : widget.isFocused() ? 1.0F : widget.isHovered() ? 0.5F : 0.0F;
		int edge = mix(EDGE, EDGE_LIT, lit, alpha);
		graphics.fill(left, top, right, top + 1, edge);
		graphics.fill(left, bottom - 1, right, bottom, edge);
		graphics.fill(left, top + 1, left + 1, bottom - 1, edge);
		graphics.fill(right - 1, top + 1, right, bottom - 1, edge);
		graphics.fill(left + 1, top + 1, right - 1, bottom - 1, color(TitleScene.INK, 0.94F * alpha));
	}

	static void track(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
		graphics.fill(x, y, x + width, y + height, color(TitleScene.INK, 0.7F));
	}

	static void panel(GuiGraphicsExtractor graphics, AbstractWidget widget) {
		graphics.fill(widget.getX(), widget.getY(), widget.getRight(), widget.getBottom(), color(TitleScene.INK, 0.42F));
	}

	static void lines(GuiGraphicsExtractor graphics, AbstractWidget widget) {
		int color = color(EDGE_LIT, 0.45F);
		graphics.fill(widget.getX(), widget.getY() - 1, widget.getRight(), widget.getY(), color);
		graphics.fill(widget.getX(), widget.getBottom(), widget.getRight(), widget.getBottom() + 1, color);
	}

	private static int color(int rgb, float alpha) {
		return ARGB.color(Math.round(255.0F * alpha), rgb);
	}

	private static int mix(int from, int to, float amount, float alpha) {
		return ARGB.color(Math.round(255.0F * alpha), channel(from >> 16, to >> 16, amount), channel(from >> 8, to >> 8, amount), channel(from, to, amount));
	}

	private static int channel(int from, int to, float amount) {
		from &= 0xFF;
		return Math.round(from + ((to & 0xFF) - from) * amount);
	}

	private static final class Glow {
		private float value;
		private long updatedAt = Util.getMillis();

		float step(boolean lit) {
			long now = Util.getMillis();
			float target = lit ? 1.0F : 0.0F;
			this.value += (target - this.value) * TitleScene.approach(now - this.updatedAt, lit ? FADE_IN_MS : FADE_OUT_MS);
			if (Math.abs(target - this.value) < 0.004F) {
				this.value = target;
			}

			this.updatedAt = now;
			return this.value;
		}
	}
}
