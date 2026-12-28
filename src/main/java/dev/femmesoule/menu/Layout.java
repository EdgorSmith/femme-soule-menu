package dev.femmesoule.menu;

record Layout(float scale, float characterX, int columnX, float logoScale) {
	private static final int HALF_BUTTON = 100;
	private static final int MARGIN = 6;
	private static final float HALF_BODY = 487.0F;
	private static final float HALF_FACE = 200.0F;

	static Layout of(int width, int height) {
		float scale = height / 1080.0F;
		float halfBody = HALF_BODY * scale;
		float halfFace = HALF_FACE * scale;
		float characterX = Math.max(0.7F * width, width - 960.0F * scale);
		int columnX = Math.round((characterX - halfBody) / 2.0F);
		columnX = Math.max(HALF_BUTTON + MARGIN, Math.min(columnX, width / 2));
		float columnRight = columnX + HALF_BUTTON + MARGIN;
		characterX = Math.max(characterX, Math.min(columnRight + halfFace, width - halfFace));
		characterX = Math.max(characterX, Math.min(columnRight - 3.0F + halfBody, width - halfBody));
		return new Layout(scale, characterX, columnX, Math.min(1.0F, (columnX - MARGIN) / 128.0F));
	}
}
