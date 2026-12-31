package dev.femmesoule.menu;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix3x2f;

// The menu is drawn with 2D matrices, before 1.21.6 the game only had 3D ones
record FlatPose(PoseStack stack) {
	void pushMatrix() {
		this.stack.pushPose();
	}

	void popMatrix() {
		this.stack.popPose();
	}

	void translate(float x, float y) {
		this.stack.translate(x, y, 0.0F);
	}

	void scale(float scale) {
		this.scale(scale, scale);
	}

	void scale(float x, float y) {
		this.stack.scale(x, y, 1.0F);
	}

	void rotate(float angle) {
		this.stack.last().pose().rotateZ(angle);
	}

	void mul(Matrix3x2f matrix) {
		this.stack.last().pose().mul(matrix);
	}
}
