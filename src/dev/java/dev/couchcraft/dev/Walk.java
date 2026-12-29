package dev.couchcraft.dev;

import net.minecraft.client.player.LocalPlayer;

/** How far a player goes, and how much they turn, from a moment on. */
final class Walk {
	private final int slot;
	private double x;
	private double z;
	private float yaw;

	Walk(final int slot) {
		this.slot = slot;
	}

	void start() {
		LocalPlayer player = Players.get(this.slot).player();
		this.x = player.getX();
		this.z = player.getZ();
		this.yaw = player.getYRot();
	}

	double blocks() {
		LocalPlayer player = Players.get(this.slot).player();
		return Math.hypot(player.getX() - this.x, player.getZ() - this.z);
	}

	float degrees() {
		return Math.abs(Players.get(this.slot).player().getYRot() - this.yaw);
	}

	void checkMoved(final String name) {
		Checks.check(name, this.blocks() >= 0.5, String.format("%s moved %.2f blocks", Players.tag(this.slot), this.blocks()));
	}
}
