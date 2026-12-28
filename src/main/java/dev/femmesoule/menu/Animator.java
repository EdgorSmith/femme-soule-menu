package dev.femmesoule.menu;

final class Animator {
	private static final float CLIP_BLEND = 5.0F;
	private static final float NO_REWIND_BLEND = 8.0F;

	private final Clip idle;
	private Clip clip;
	private Phase phase = Phase.LOOP;
	private float time;
	private Pose previous;
	private Pose current;
	private float mixAge;
	private float mixLength;
	private boolean changingClip;
	private float clipAge = 1000.0F;

	Animator(Clip idle) {
		this.idle = idle;
		this.clip = idle;
		this.current = new Pose(idle, this.frame());
		this.previous = this.current;
	}

	Pose previous() {
		return this.previous;
	}

	Pose current() {
		return this.current;
	}

	float mix() {
		return this.isMixing() ? this.mixAge / this.mixLength : 1.0F;
	}

	float clipAge() {
		return this.clipAge;
	}

	void update(Clip target, float delta) {
		this.mixAge += delta;
		this.clipAge += delta;
		if (target == this.clip) {
			if (this.phase == Phase.OUTRO) {
				this.phase = Phase.INTRO;
			}
		} else if (!this.changingClip || !this.isMixing()) {
			if (target != this.idle || this.clip.intro().isEmpty() || !this.clip.rewind()) {
				this.start(target);
				delta = 0.0F;
			} else if (this.phase != Phase.OUTRO) {
				if (this.phase == Phase.LOOP) {
					this.time = this.clip.introLength();
				}

				this.phase = Phase.OUTRO;
			}
		}

		this.advance(delta);
		this.showFrame();
	}

	private boolean isMixing() {
		return this.mixAge < this.mixLength;
	}

	private void advance(float delta) {
		switch (this.phase) {
			case INTRO:
				this.time += delta;
				if (this.time >= this.clip.introLength()) {
					this.time = (this.time - this.clip.introLength()) % this.clip.loopLength();
					this.phase = Phase.LOOP;
				}
				break;
			case LOOP:
				this.time = (this.time + delta) % this.clip.loopLength();
				break;
			case OUTRO:
				this.time -= delta;
				if (this.time <= 0.0F) {
					this.start(this.idle);
				}
		}
	}

	private void showFrame() {
		Frame frame = this.frame();
		boolean clipChanged = this.clip != this.current.clip();
		if (clipChanged || frame != this.current.frame()) {
			if (clipChanged || !this.changingClip || !this.isMixing()) {
				this.previous = this.current;
				this.mixAge = 0.0F;
				this.mixLength = !clipChanged ? this.clip.blend() : (this.previous.clip().rewind() ? CLIP_BLEND : NO_REWIND_BLEND);
				this.changingClip = clipChanged;
			}

			this.current = new Pose(this.clip, frame);
		}
	}

	private Frame frame() {
		return Clip.frameAt(this.phase == Phase.LOOP ? this.clip.loop() : this.clip.intro(), this.time);
	}

	private void start(Clip next) {
		this.clip = next;
		this.phase = next.intro().isEmpty() ? Phase.LOOP : Phase.INTRO;
		this.time = 0.0F;
		this.clipAge = 0.0F;
	}

	private enum Phase {
		INTRO,
		LOOP,
		OUTRO
	}

	record Pose(Clip clip, Frame frame) {
	}
}
