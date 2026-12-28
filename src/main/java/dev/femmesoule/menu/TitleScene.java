package dev.femmesoule.menu;

import com.mojang.logging.LogUtils;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.slf4j.Logger;

public final class TitleScene {
	static final String MOD_ID = "femme_soule_menu";
	static final Logger LOGGER = LogUtils.getLogger();
	static final int INK = 0x0B080D;
	private static final int ROSE = 0xCE7A90;

	private static final Mood IDLE = new Mood(SceneAssets.IDLE, ROSE);
	private static final Mood OTHER_BUTTONS = new Mood("overkill", ROSE);
	private static final Map<String, Mood> MOODS = Map.of(
		"menu.singleplayer", new Mood("toast", 0xE0708C),
		"menu.playdemo", new Mood("toast", 0xE0708C),
		"menu.multiplayer", new Mood("groove", 0xA070E0),
		"menu.online", new Mood("weak_drink", 0xE89850),
		"menu.options", new Mood("rule", 0x6F8CE0),
		"menu.quit", new Mood("bow", 0x8C4A68),
		"gui.friends.open", new Mood("toast_tipsy", 0xE070B8),
		"options.accessibility", new Mood("happy", 0xE88098),
		"options.language", new Mood("yes", 0x58B8A8),
		"modmenu.title", new Mood("laugh", 0xB080D8)
	);

	private static final int TICKS_PER_SECOND = 24;
	private static final int BACKGROUND_WIDTH = 960;
	private static final int BACKGROUND_HEIGHT = 540;
	private static final float ART_HEIGHT = 1080.0F;
	private static final float ENTRANCE_MS = 900.0F;
	private static final long REACT_MS = 70L;
	private static final long RELAX_MS = 160L;
	private static final long FAREWELL_MS = 1300L;
	private static final long UNUSED_MS = 1000L;
	private static final int COLUMN_REACH = 128;
	private static final int LOGO_TOP = 30;
	private static final float SLIDE_MS = 2600.0F;
	private static final float SLIDE_FADE = 0.09F;
	private static final int SLIDE_HEIGHT = 44;
	private static final int SLIDE_MIN_HEIGHT = 20;
	private static final long SLIDE_RESTART_MS = 500L;

	private static final Set<AbstractWidget> SHIFTED = Collections.newSetFromMap(new IdentityHashMap<>());
	private static final float[] ACCENT = {206.0F, 122.0F, 144.0F};

	private static SceneAssets assets;
	private static Animator animator;
	private static boolean failed;
	private static long lastDraw;
	private static long shownSince;
	private static boolean themed;
	private static boolean onTitle;
	private static boolean lastOnTitle = true;
	private static long menuSince;
	private static float depth;
	private static int mouseX;
	private static int mouseY;
	private static float lookX;
	private static float lookY;
	private static Mood wanted = IDLE;
	private static Mood chosen = IDLE;
	private static long wantedSince;
	private static long slideSince;
	private static long slideDrawn;

	private TitleScene() {
	}

	public static void beginScreen(int x, int y) {
		themed = false;
		onTitle = false;
		mouseX = x;
		mouseY = y;
	}

	public static boolean drawTitle(GuiGraphicsExtractor graphics, int width, int height, List<? extends GuiEventListener> widgets) {
		if (!prepare()) {
			return false;
		}

		Layout layout = Layout.of(width, height);
		shiftWidgets(widgets, width, layout);
		onTitle = true;
		render(graphics, width, height, layout, widgets);
		return true;
	}

	public static boolean drawMenu(GuiGraphicsExtractor graphics, int width, int height) {
		if (assets == null && Minecraft.getInstance().level != null || !prepare()) {
			return false;
		}

		render(graphics, width, height, Layout.of(width, height), List.of());
		return true;
	}

	public static void endTitle() {
		onTitle = false;
	}

	public static void tick() {
		if (Minecraft.getInstance().level != null && (failed || assets != null && Util.getMillis() - lastDraw > UNUSED_MS)) {
			close();
			failed = false;
		}
	}

	private static boolean prepare() {
		if (failed) {
			return false;
		}

		try {
			if (assets == null) {
				Minecraft minecraft = Minecraft.getInstance();
				assets = new SceneAssets(minecraft.getResourceManager(), minecraft.getTextureManager());
				animator = new Animator(assets.clip(SceneAssets.IDLE));
			}

			assets.uploadPending();
			failed = assets.isBroken();
		} catch (Exception e) {
			LOGGER.error("Could not load the menu scene", e);
			failed = true;
		}

		if (failed) {
			LOGGER.warn("Falling back to the vanilla panorama");
			close();
		}

		return !failed;
	}

	private static void close() {
		if (assets != null) {
			assets.close();
		}

		assets = null;
		animator = null;
		shownSince = 0L;
		wanted = IDLE;
		chosen = IDLE;
		lastOnTitle = true;
		SHIFTED.clear();
	}

	private static void render(GuiGraphicsExtractor graphics, int width, int height, Layout layout, List<? extends GuiEventListener> widgets) {
		themed = true;
		long now = Util.getMillis();
		if (onTitle != lastOnTitle) {
			lastOnTitle = onTitle;
			menuSince = now;
			chosen = wanted;
		}

		graphics.fill(0, 0, width, height, ARGB.opaque(INK));
		if (!assets.isReady()) {
			shownSince = 0L;
			lastDraw = now;
			return;
		}

		float targetDepth = onTitle ? 0.0F : 1.0F;
		if (shownSince == 0L) {
			depth = targetDepth;
			shownSince = now;
			lastDraw = now;
		}

		long elapsed = Math.min(now - lastDraw, 1000L);
		lastDraw = now;
		updateMood(widgets, now);
		Clip clip = assets.clip(chosen.clip());
		animator.update(assets.isReady(clip) ? clip : assets.clip(SceneAssets.IDLE), elapsed * TICKS_PER_SECOND / 1000.0F);
		float motion = Math.min(1.0F, Minecraft.getInstance().options.panoramaSpeed().get().floatValue());
		float follow = approach(elapsed, 220.0F);
		lookX += (Mth.clamp(2.0F * mouseX / width - 1.0F, -1.0F, 1.0F) * motion - lookX) * follow;
		lookY += (Mth.clamp(2.0F * mouseY / height - 1.0F, -1.0F, 1.0F) * motion - lookY) * follow;
		depth += (targetDepth - depth) * approach(elapsed, 170.0F);
		stepAccent(chosen.color(), approach(elapsed, 260.0F));
		int accent = accent();
		float characterX = Mth.lerp(depth, layout.characterX(), Math.max(layout.characterX(), width * 0.8F));
		float seconds = (now - shownSince) / 1000.0F;
		float entrance = 1.0F - (float) Math.pow(1.0F - Math.min(1.0F, (now - shownSince) / ENTRANCE_MS), 3.0);
		float breath = Mth.sin(seconds * 1.65F) * motion;
		drawBackground(graphics, width, height, ARGB.white(entrance));
		graphics.fillGradient(0, 0, width, height / 4, ARGB.color(110, INK), ARGB.color(0, INK));
		Ambience.glow(graphics, width * 0.5F, height * 0.5F, width * 1.7F, height * 1.9F, accent, 0.3F * depth * entrance);
		Ambience.glow(graphics, characterX, height * 0.46F, height * 2.0F, height * 1.6F, accent, (0.46F + 0.04F * breath) * entrance);
		drawShade(graphics, height, layout);
		Ambience.sparks(graphics, width, height, seconds, lookX, motion * entrance);
		drawCharacter(graphics, height, layout, characterX, breath, seconds, motion, entrance);
		Ambience.bokeh(graphics, width, height, seconds, lookX, motion * entrance);
		graphics.fill(0, 0, width, height, ARGB.color(Math.round(125.0F * depth), INK));
		graphics.fillGradient(0, height - 34, width, height, ARGB.color(0, INK), ARGB.color(190, INK));
	}

	private static void drawBackground(GuiGraphicsExtractor graphics, int width, int height, int tint) {
		float scale = (1.04F + 0.05F * depth) * Math.max(width / (float) BACKGROUND_WIDTH, height / (float) BACKGROUND_HEIGHT);
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate((width - BACKGROUND_WIDTH * scale) / 2.0F - lookX * width * 0.012F, (height - BACKGROUND_HEIGHT * scale) / 2.0F - lookY * height * 0.012F);
		pose.scale(scale);
		graphics.blit(RenderPipelines.GUI_TEXTURED, SceneAssets.BACKGROUND, 0, 0, 0.0F, 0.0F, BACKGROUND_WIDTH, BACKGROUND_HEIGHT, BACKGROUND_WIDTH, BACKGROUND_HEIGHT, tint);
		pose.popMatrix();
	}

	private static void drawShade(GuiGraphicsExtractor graphics, int height, Layout layout) {
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(0.0F, height);
		pose.rotate((float) (-Math.PI / 2));
		graphics.fillGradient(0, 0, height, layout.columnX() * 2 + 40, ARGB.color(Math.round(200.0F * (1.0F - depth)), INK), ARGB.color(0, INK));
		pose.popMatrix();
	}

	private static void drawCharacter(GuiGraphicsExtractor graphics, int height, Layout layout, float x, float breath, float seconds, float motion, float entrance) {
		float clipSeconds = animator.clipAge() / TICKS_PER_SECOND;
		float bounce = -0.03F * motion * (float) Math.exp(-7.0F * clipSeconds) * Mth.sin(14.0F * clipSeconds);
		float stretch = 0.005F * breath + bounce;
		float lean = 0.012F * lookX + 0.004F * motion * Mth.sin(seconds * 0.7F);
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(x + height * (0.006F * lookX + 0.05F * (1.0F - entrance)), height);
		pose.mul(new Matrix3x2f(1.0F - 0.5F * stretch, 0.0F, -lean, 1.0F + stretch, 0.0F, 0.0F));
		pose.scale(1.0F + 0.07F * depth);
		float mix = animator.mix();
		if (mix < 1.0F) {
			drawPose(graphics, layout, animator.previous(), entrance * (1.0F - ease((mix - 0.3F) / 0.6F)));
			drawPose(graphics, layout, animator.current(), entrance * ease(mix / 0.6F));
		} else {
			drawPose(graphics, layout, animator.current(), entrance);
		}

		pose.popMatrix();
	}

	private static void drawPose(GuiGraphicsExtractor graphics, Layout layout, Animator.Pose pose, float alpha) {
		if (alpha <= 0.0F) {
			return;
		}

		Clip clip = pose.clip();
		Frame frame = pose.frame();
		float scale = layout.scale() * clip.scale();
		Matrix3x2fStack matrices = graphics.pose();
		matrices.pushMatrix();
		matrices.translate((frame.x() - clip.cx()) * scale, (frame.y() - ART_HEIGHT) * scale);
		matrices.scale(scale / assets.textureScale());
		graphics.blit(RenderPipelines.GUI_TEXTURED, frame.texture(), 0, 0, 0.0F, 0.0F, frame.width(), frame.height(), frame.width(), frame.height(), ARGB.white(alpha));
		matrices.popMatrix();
	}

	private static float ease(float t) {
		t = Mth.clamp(t, 0.0F, 1.0F);
		return t * t * (3.0F - 2.0F * t);
	}

	static float approach(long elapsed, float duration) {
		return 1.0F - (float) Math.exp(-elapsed / duration);
	}

	static int accent() {
		return Math.round(ACCENT[0]) << 16 | Math.round(ACCENT[1]) << 8 | Math.round(ACCENT[2]);
	}

	private static void stepAccent(int color, float amount) {
		for (int i = 0; i < 3; i++) {
			ACCENT[i] += ((color >> 16 - 8 * i & 0xFF) - ACCENT[i]) * amount;
		}
	}

	private static void updateMood(List<? extends GuiEventListener> widgets, long now) {
		if (!onTitle) {
			if (now - menuSince >= FAREWELL_MS && !chosen.isIdle()) {
				chosen = new Mood(SceneAssets.IDLE, chosen.color());
				wanted = chosen;
			}
		} else {
			Mood hovered = hoveredMood(widgets);
			if (!hovered.equals(wanted)) {
				wanted = hovered;
				wantedSince = now;
			}

			if (now - wantedSince >= (wanted.isIdle() ? RELAX_MS : REACT_MS)) {
				chosen = wanted;
			}
		}
	}

	private static Mood hoveredMood(List<? extends GuiEventListener> widgets) {
		AbstractWidget focused = null;

		for (GuiEventListener listener : widgets) {
			if (listener instanceof AbstractWidget widget && widget.visible && isMenuButton(widget)) {
				if (widget.isHovered()) {
					return moodOf(widget);
				}

				if (widget.isFocused()) {
					focused = widget;
				}
			}
		}

		return focused != null && Minecraft.getInstance().getLastInputType().isKeyboard() ? moodOf(focused) : IDLE;
	}

	private static Mood moodOf(AbstractWidget widget) {
		return widget.getMessage().getContents() instanceof TranslatableContents text ? MOODS.getOrDefault(text.getKey(), OTHER_BUTTONS) : OTHER_BUTTONS;
	}

	public static void onWidgetsRebuilt() {
		SHIFTED.clear();
	}

	private static void shiftWidgets(List<? extends GuiEventListener> widgets, int width, Layout layout) {
		int center = width / 2;

		for (GuiEventListener listener : widgets) {
			if (listener instanceof AbstractWidget widget && isMenuButton(widget) && widget.getX() >= center - COLUMN_REACH && widget.getRight() <= center + COLUMN_REACH && SHIFTED.add(widget)) {
				widget.setX(widget.getX() + layout.columnX() - center);
			}
		}
	}

	private static boolean isMenuButton(AbstractWidget widget) {
		return !(widget instanceof PlainTextButton);
	}

	public static void drawInColumn(GuiGraphicsExtractor graphics, int width, int height, boolean scaled, Runnable draw) {
		if (!onTitle) {
			draw.run();
		} else {
			Layout layout = Layout.of(width, height);
			Matrix3x2fStack pose = graphics.pose();
			pose.pushMatrix();
			pose.translate(layout.columnX(), LOGO_TOP);
			pose.scale(scaled ? layout.logoScale() : 1.0F);
			pose.translate(-(width / 2), -LOGO_TOP);
			draw.run();
			pose.popMatrix();
		}
	}

	public static void drawSplash(GuiGraphicsExtractor graphics, int width, int height, Runnable draw) {
		if (!onTitle) {
			draw.run();
		} else {
			drawInColumn(graphics, width, height, true, () -> {
				// where vanilla anchors the splash text
				float x = width / 2.0F + 123.0F;
				float y = 69.0F;
				Matrix3x2fStack pose = graphics.pose();
				pose.pushMatrix();
				pose.translate(x - 26.0F, y + 2.0F);
				pose.scale(0.75F);
				pose.translate(-x, -y);
				draw.run();
				pose.popMatrix();
			});
		}
	}

	public static void drawSlider(GuiGraphicsExtractor graphics, AbstractWidget button, int space) {
		if (themed && assets != null && assets.isReady() && space >= SLIDE_MIN_HEIGHT) {
			Clip clip = assets.clip(SceneAssets.SLIDE);
			if (assets.isReady(clip)) {
				long now = Util.getMillis();
				if (now - slideDrawn > SLIDE_RESTART_MS) {
					slideSince = now;
				}

				slideDrawn = now;
				long elapsed = now - slideSince;
				Frame frame = Clip.frameAt(clip.loop(), elapsed * TICKS_PER_SECOND / 1000.0F % clip.loopLength());
				float scale = (float) Math.min(SLIDE_HEIGHT, space) / frame.height();
				float progress = elapsed / SLIDE_MS % 1.0F;
				float x = button.getX() + (button.getWidth() - frame.width() * scale) * (1.0F - progress);
				float alpha = ease(Math.min(progress, 1.0F - progress) / SLIDE_FADE);
				Matrix3x2fStack pose = graphics.pose();
				pose.pushMatrix();
				pose.translate(x, button.getY() + 1 - frame.height() * scale);
				pose.scale(scale);
				graphics.blit(
					RenderPipelines.GUI_TEXTURED, frame.texture(), 0, 0, 0.0F, 0.0F, frame.width(), frame.height(), frame.width(), frame.height(), ARGB.white(alpha)
				);
				pose.popMatrix();
			}
		}
	}

	public static boolean drawScrollTrack(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
		if (themed) {
			Buttons.track(graphics, x, y, width, height);
		}

		return themed;
	}

	public static boolean drawScroller(GuiGraphicsExtractor graphics, AbstractWidget area, int x, int y, int width, int height) {
		if (themed) {
			boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= area.getY() && mouseY < area.getBottom();
			Buttons.handle(graphics, x, y, width, height, hovered, 1.0F);
		}

		return themed;
	}

	public static boolean isThemed() {
		return themed;
	}

	public static boolean drawButton(GuiGraphicsExtractor graphics, AbstractWidget button, boolean highlighted) {
		if (themed) {
			Buttons.draw(graphics, button, highlighted && button.active, assets != null && assets.isReady());
		}

		return themed;
	}

	public static boolean drawSliderHandle(GuiGraphicsExtractor graphics, AbstractWidget slider, int x, int y, int width, int height) {
		if (themed) {
			Buttons.handle(graphics, x, y, width, height, slider.active && slider.isHoveredOrFocused(), Buttons.alpha(slider));
		}

		return themed;
	}

	public static boolean drawField(GuiGraphicsExtractor graphics, AbstractWidget field) {
		if (themed) {
			Buttons.field(graphics, field);
		}

		return themed;
	}

	public static boolean drawListBackground(GuiGraphicsExtractor graphics, AbstractWidget list) {
		if (themed) {
			Buttons.panel(graphics, list);
		}

		return themed;
	}

	public static boolean drawListLines(GuiGraphicsExtractor graphics, AbstractWidget list) {
		if (themed) {
			Buttons.lines(graphics, list);
		}

		return themed;
	}

	private record Mood(String clip, int color) {
		boolean isIdle() {
			return this.clip.equals(SceneAssets.IDLE);
		}
	}
}
