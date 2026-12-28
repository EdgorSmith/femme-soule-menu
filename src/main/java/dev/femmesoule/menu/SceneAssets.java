package dev.femmesoule.menu;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

final class SceneAssets implements AutoCloseable {
	static final Identifier BACKGROUND = id("textures/gui/background.png");
	static final Identifier GLOW = id("textures/gui/glow.png");
	static final String IDLE = "idle";
	static final String SLIDE = "slide";
	private static final long UPLOAD_BUDGET_NS = 3_000_000L;
	private static final int DECODED_AHEAD = 3;

	private final TextureManager textures;
	private final Map<String, Clip> clips = new HashMap<>();
	private final float textureScale;
	private final BlockingQueue<Decoded> decoded = new ArrayBlockingQueue<>(DECODED_AHEAD);
	private final Set<Identifier> uploaded = new HashSet<>();
	private final Set<Clip> readyClips = Collections.newSetFromMap(new IdentityHashMap<>());
	private final Set<Identifier> essential;
	private final Thread loader;
	private int pending;
	private boolean ready;
	private boolean broken;
	private volatile boolean closed;

	SceneAssets(ResourceManager resources, TextureManager textures) throws IOException {
		this.textures = textures;

		JsonObject json;
		try (InputStreamReader reader = new InputStreamReader(open(resources, id("clips.json")), StandardCharsets.UTF_8)) {
			json = JsonParser.parseReader(reader).getAsJsonObject();
		}

		this.textureScale = json.get("texture_scale").getAsFloat();
		this.readClips(json);
		Set<Identifier> queue = new LinkedHashSet<>(List.of(BACKGROUND, GLOW));
		this.clip(IDLE).frames().map(Frame::texture).forEach(queue::add);
		this.essential = Set.copyOf(queue);
		this.clip(SLIDE).frames().map(Frame::texture).forEach(queue::add);
		this.clips.values().stream().flatMap(Clip::frames).map(Frame::texture).forEach(queue::add);
		this.pending = queue.size();
		this.loader = Thread.ofPlatform().daemon().name("Femme Soule Menu loader").start(() -> this.decodeAll(resources, queue));
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(TitleScene.MOD_ID, path);
	}

	private static InputStream open(ResourceManager resources, Identifier id) throws IOException {
		Resource resource = resources.getResource(id).orElse(null);
		if (resource != null) {
			return resource.open();
		}

		InputStream bundled = SceneAssets.class.getResourceAsStream("/assets/" + id.getNamespace() + "/" + id.getPath());
		if (bundled == null) {
			throw new FileNotFoundException(id.toString());
		}

		return bundled;
	}

	private void readClips(JsonObject json) {
		Map<String, Frame> frames = new HashMap<>();
		json.getAsJsonObject("frames").asMap().forEach((name, element) -> {
			JsonObject frame = element.getAsJsonObject();
			frames.put(name, new Frame(
				id("textures/gui/soule/" + name + ".png"),
				frame.get("x").getAsFloat(),
				frame.get("y").getAsFloat(),
				frame.get("w").getAsInt(),
				frame.get("h").getAsInt()
			));
		});
		json.getAsJsonObject("clips").asMap().forEach((name, element) -> {
			JsonObject clip = element.getAsJsonObject();
			this.clips.put(name, new Clip(
				name,
				clip.get("cx").getAsFloat(),
				clip.get("scale").getAsFloat(),
				clip.get("blend").getAsFloat(),
				!clip.has("rewind") || clip.get("rewind").getAsBoolean(),
				steps(clip.getAsJsonArray("intro"), frames),
				steps(clip.getAsJsonArray("loop"), frames)
			));
		});
	}

	private static List<Clip.Step> steps(JsonArray json, Map<String, Frame> frames) {
		List<Clip.Step> steps = new ArrayList<>(json.size());

		for (JsonElement element : json) {
			JsonArray pair = element.getAsJsonArray();
			Frame frame = frames.get(pair.get(0).getAsString());
			if (frame == null) {
				throw new IllegalArgumentException("Unknown frame " + pair.get(0));
			}

			steps.add(new Clip.Step(frame, pair.get(1).getAsFloat()));
		}

		return List.copyOf(steps);
	}

	private void decodeAll(ResourceManager resources, Set<Identifier> queue) {
		try {
			for (Identifier id : queue) {
				if (this.closed) {
					break;
				}

				NativeImage image = null;

				try (InputStream stream = open(resources, id)) {
					image = NativeImage.read(stream);
				} catch (Exception e) {
					TitleScene.LOGGER.warn("Could not read {}", id, e);
				}

				try {
					this.decoded.put(new Decoded(id, image));
				} catch (InterruptedException e) {
					if (image != null) {
						image.close();
					}
					break;
				}
			}
		} finally {
			if (this.closed) {
				this.discardDecoded();
			}
		}
	}

	private void discardDecoded() {
		Decoded next;
		while ((next = this.decoded.poll()) != null) {
			if (next.image != null) {
				next.image.close();
			}
		}
	}

	void uploadPending() {
		long start = System.nanoTime();

		while (this.uploadNext() && System.nanoTime() - start < UPLOAD_BUDGET_NS) {
		}
	}

	private boolean uploadNext() {
		Decoded next = this.pending == 0 ? null : this.decoded.poll();
		if (next != null) {
			this.pending--;
			if (next.image == null) {
				this.broken |= this.essential.contains(next.id);
			} else {
				try (NativeImage image = next.image) {
					this.textures.register(next.id, new SmoothTexture(next.id, image));
				}

				this.uploaded.add(next.id);
				this.ready = this.ready || this.uploaded.containsAll(this.essential);
				if (this.pending == 0) {
					TitleScene.LOGGER.info("Loaded {} textures", this.uploaded.size());
				}
			}
		}

		return next != null;
	}

	boolean isBroken() {
		return this.broken;
	}

	boolean isReady() {
		return this.ready;
	}

	boolean isReady(Clip clip) {
		return this.readyClips.contains(clip) || clip.frames().allMatch(frame -> this.uploaded.contains(frame.texture())) && this.readyClips.add(clip);
	}

	Clip clip(String name) {
		Clip clip = this.clips.get(name);
		if (clip == null) {
			throw new IllegalArgumentException("Unknown clip " + name);
		}

		return clip;
	}

	float textureScale() {
		return this.textureScale;
	}

	@Override
	public void close() {
		this.closed = true;
		this.loader.interrupt();
		this.discardDecoded();
		this.uploaded.forEach(this.textures::release);
		this.uploaded.clear();
	}

	private record Decoded(Identifier id, NativeImage image) {
	}

	private static final class SmoothTexture extends AbstractTexture {
		SmoothTexture(Identifier id, NativeImage image) {
			GpuDevice device = RenderSystem.getDevice();
			this.texture = device.createTexture(id::toString, GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, GpuFormat.RGBA8_UNORM, image.getWidth(), image.getHeight(), 1, 1);
			this.textureView = device.createTextureView(this.texture);
			this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
			device.createCommandEncoder().writeToTexture(this.texture, image);
		}
	}
}
