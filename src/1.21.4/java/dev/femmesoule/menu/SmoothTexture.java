package dev.femmesoule.menu;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;

final class SmoothTexture extends AbstractTexture {
	SmoothTexture(Identifier id, NativeImage image) {
		TextureUtil.prepareImage(this.getId(), image.getWidth(), image.getHeight());
		this.setFilter(true, false);
		this.setClamp(true);
		image.upload(0, 0, 0, false);
	}
}
