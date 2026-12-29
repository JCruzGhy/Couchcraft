package dev.couchcraft.context;

/** How far a guest has got. They only move forward: someone who left and comes back is a new guest. */
enum GuestStage {
	/** They have a screen, and are choosing a profile on it. */
	CHOOSING,
	/** Logging in with their profile. */
	CONNECTING,
	/** In the world. P1 always is, as far as the couch is concerned. */
	PLAYING,
	/** Out, with everything of theirs freed. What was still on its way to them must do nothing. */
	GONE
}
