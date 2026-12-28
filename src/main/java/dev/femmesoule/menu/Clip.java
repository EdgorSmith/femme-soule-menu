package dev.femmesoule.menu;

import java.util.List;
import java.util.stream.Stream;

record Clip(String name, float cx, float scale, float blend, boolean rewind, List<Step> intro, List<Step> loop, float introLength, float loopLength) {
	Clip(String name, float cx, float scale, float blend, boolean rewind, List<Step> intro, List<Step> loop) {
		this(name, cx, scale, blend, rewind, intro, loop, length(intro), length(loop));
		if (this.loopLength <= 0.0F) {
			throw new IllegalArgumentException("Clip " + name + " has an empty loop");
		}
	}

	private static float length(List<Step> steps) {
		float length = 0.0F;

		for (Step step : steps) {
			length += step.ticks;
		}

		return length;
	}

	static Frame frameAt(List<Step> steps, float time) {
		for (Step step : steps) {
			time -= step.ticks;
			if (time < 0.0F) {
				return step.frame;
			}
		}

		return steps.getLast().frame;
	}

	Stream<Frame> frames() {
		return Stream.concat(this.intro.stream(), this.loop.stream()).map(Step::frame);
	}

	record Step(Frame frame, float ticks) {
	}
}
