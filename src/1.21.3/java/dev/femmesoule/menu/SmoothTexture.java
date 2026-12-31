package dev.femmesoule.menu;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

final class SmoothTexture extends AbstractTexture {
	SmoothTexture(Identifier id, NativeImage image) {
		// the game sets the filter again on every draw and takes it from here
		this.defaultBlur = true;
		TextureUtil.prepareImage(this.getId(), image.getWidth(), image.getHeight());
		image.upload(0, 0, 0, 0, 0, image.getWidth(), image.getHeight(), true, true, false, false);
	}

	@Override
	public void load(ResourceManager resources) {
	}
}
