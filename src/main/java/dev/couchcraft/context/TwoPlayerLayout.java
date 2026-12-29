package dev.couchcraft.context;

/** How two players split the window. */
public enum TwoPlayerLayout {
	/** P1 on top, P2 below: the classic console default. */
	STACKED,
	/** P1 left, P2 right. */
	SIDE_BY_SIDE;

	public TwoPlayerLayout other() {
		return this == STACKED ? SIDE_BY_SIDE : STACKED;
	}
}
